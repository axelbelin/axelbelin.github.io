package io.github.axelbelin.html.parsing;

import io.github.axelbelin.html.HtmlContentLocation;

import java.util.regex.Pattern;

import static io.github.axelbelin.html.HtmlContentLocation.AFTER_BODY;
import static io.github.axelbelin.html.HtmlContentLocation.AFTER_HEAD;
import static io.github.axelbelin.html.HtmlContentLocation.BEFORE_HEAD;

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
        var lastStartIndex = 0;
        var lastEndIndex = 0;
        var htmlFileSize = rawHtmlFileContent.length();
        var anyMatch = true;
        while(anyMatch || (lastStartIndex <= htmlFileSize && lastEndIndex < htmlFileSize)) {
            if (headMatcher.find()) {
                lastLocation = HtmlContentLocation.INSIDE_HEAD;
                lastStartIndex = headMatcher.start();
                lastEndIndex = headMatcher.end();
                htmlFile.insertContent(
                        lastLocation,
                        new HtmlContent.HeadContent(lastStartIndex, headMatcher.group(), lastEndIndex)
                );

                // TODO ICICIICIC update body + no tag matchers

            } else if(bodyMatcher.find()) {
                lastLocation = HtmlContentLocation.INSIDE_BODY;
                lastStartIndex = bodyMatcher.start();
                lastEndIndex = bodyMatcher.end();
                htmlFile.insertContent(
                        lastLocation,
                        new HtmlContent.BodyContent(lastStartIndex, bodyMatcher.group(), lastEndIndex)
                );

                // TODO update head + no tag matchers

            } else if(commentMatcher.find()) {
                lastStartIndex = commentMatcher.start();
                lastEndIndex = commentMatcher.end();
                htmlFile.insertContent(
                        lastLocation,
                        new HtmlContent.CommentContent(lastStartIndex, commentMatcher.group(), lastEndIndex)
                );

                // TODO update head + body + no tag matchers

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

                lastStartIndex = noTaggedMatcher.start();
                lastEndIndex = noTaggedMatcher.end();
                htmlFile.insertContent(
                        lastLocation,
                        new HtmlContent.NoTaggedContent(lastStartIndex, group, lastEndIndex)
                );

            } else {
                anyMatch = false;
            }
        }
    }
}
