package io.github.axelbelin.html.parsing;

import static io.github.axelbelin.html.parsing.HtmlRegexString.END_COMMENT;
import static io.github.axelbelin.html.parsing.HtmlRegexString.START_COMMENT;

public interface HtmlContent {
    int startIndex();
    String content();
    int endIndex();

    interface CommentContent extends HtmlContent {
        default String commentContent() {
            return content()
                    .replace(START_COMMENT.value(), "")
                    .replace(END_COMMENT.value(), "")
                    .stripIndent();
        }

        record Comment(int startIndex, String content, int endIndex) implements CommentContent {}
    }

    record HeadContent(int startIndex, String content, int endIndex) implements HtmlContent {}

    record BodyContent(int startIndex, String content, int endIndex) implements HtmlContent {}

    record NoTaggedContent(int startIndex, String content, int endIndex) implements HtmlContent {}
}
