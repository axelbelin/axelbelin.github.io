package io.github.axelbelin.html.parsing;

import io.github.axelbelin.html.contentlocation.ContentLocationComment;
import io.github.axelbelin.html.contentlocation.HtmlContentLocation;

import java.util.regex.Pattern;

import static io.github.axelbelin.html.contentlocation.HtmlContentLocation.AFTER_BODY;
import static io.github.axelbelin.html.contentlocation.HtmlContentLocation.AFTER_HEAD;
import static io.github.axelbelin.html.contentlocation.HtmlContentLocation.BEFORE_HEAD;

enum HtmlRegex {
    HEAD_TAG(HtmlRegexString.HEAD_TAG_REGEX),
    BODY_TAG(HtmlRegexString.BODY_TAG_REGEX),
    ANY_CHARACTER(HtmlRegexString.ANY_CHARACTER_REGEX),
    COMMENT(HtmlRegexString.COMMENT_REGEX);

    private final Pattern regex;

    HtmlRegex(Pattern regex) {
        this.regex = regex;
    }

    static void parseHtmlFile(String rawHtmlFileContent, EditableHtmlFile htmlFile) {
        var headMatcher = HEAD_TAG.regex.matcher(rawHtmlFileContent);
        var bodyMatcher = BODY_TAG.regex.matcher(rawHtmlFileContent);
        var commentMatcher = COMMENT.regex.matcher(rawHtmlFileContent);
        var noTaggedMatcher = ANY_CHARACTER.regex.matcher(rawHtmlFileContent);

        var lastLocation = BEFORE_HEAD;
        var remainingHtmlContent = rawHtmlFileContent;
        var anyMatch = true;
        while(anyMatch) {
            if (headMatcher.find()) {
                lastLocation = HtmlContentLocation.INSIDE_HEAD;
                var headContent = headMatcher.group();
                htmlFile.insertContent(
                        lastLocation,
                        new HtmlContent.HeadContent(headMatcher.start(), headContent, headMatcher.end())
                );

                remainingHtmlContent = remainingHtmlContent.replace(headContent, "");
                bodyMatcher.reset(remainingHtmlContent);
                noTaggedMatcher.reset(remainingHtmlContent);

            } else if(bodyMatcher.find()) {
                lastLocation = HtmlContentLocation.INSIDE_BODY;
                var bodyContent = bodyMatcher.group();
                htmlFile.insertContent(
                        lastLocation,
                        new HtmlContent.BodyContent(bodyMatcher.start(), bodyContent, bodyMatcher.end())
                );

                remainingHtmlContent = remainingHtmlContent.replace(bodyContent, "");
                headMatcher.reset(remainingHtmlContent);
                noTaggedMatcher.reset(remainingHtmlContent);

            } else if(commentMatcher.find()) {
                var startIndex = commentMatcher.start();
                var rawComment = commentMatcher.group();
                var endIndex = commentMatcher.end();
                var currentLocation = lastLocation;

                ContentLocationComment.parse(startIndex, rawComment, endIndex)
                        .ifPresentOrElse(
                                contentLocationComment ->
                                        htmlFile.insertContent(currentLocation, contentLocationComment),
                                () -> {
                                    var comment = new HtmlContent.CommentContent.Comment(
                                            startIndex, rawComment, endIndex
                                    );
                                    htmlFile.insertContent(currentLocation, comment);
                                }
                        );

                remainingHtmlContent = remainingHtmlContent.replace(rawComment, "");
                headMatcher.reset(remainingHtmlContent);
                bodyMatcher.reset(remainingHtmlContent);
                noTaggedMatcher.reset(remainingHtmlContent);

            } else if(noTaggedMatcher.find()) {
                var group = noTaggedMatcher.group();
                if(group.isEmpty()) {
                    continue;
                }

                lastLocation = switch (lastLocation) {
                    case INSIDE_HEAD -> AFTER_HEAD;
                    case INSIDE_BODY -> AFTER_BODY;
                    default -> lastLocation;
                };

                htmlFile.insertContent(
                        lastLocation,
                        new HtmlContent.NoTaggedContent(noTaggedMatcher.start(), group, noTaggedMatcher.end())
                );

            } else {
                anyMatch = false;
            }
        }
    }
}
