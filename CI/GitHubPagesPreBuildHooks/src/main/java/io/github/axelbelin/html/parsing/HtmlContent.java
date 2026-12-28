package io.github.axelbelin.html.parsing;

import static io.github.axelbelin.html.parsing.HtmlRegexString.END_COMMENT;
import static io.github.axelbelin.html.parsing.HtmlRegexString.START_COMMENT;

public sealed interface HtmlContent {
    int startIndex();
    String content();
    int endIndex();

    //    HtmlContent() {
//        this(-1, "");
//    }

    record HeadContent(int startIndex, String content, int endIndex) implements HtmlContent {}

    record BodyContent(int startIndex, String content, int endIndex) implements HtmlContent {}

    record CommentContent(int startIndex, String content, int endIndex) implements HtmlContent {
        public String commentContent() {
            return content
                    .replace(START_COMMENT.value(), "")
                    .replace(END_COMMENT.value(), "")
                    .stripIndent();
        }
    }

    record NoTaggedContent(int startIndex, String content, int endIndex) implements HtmlContent {}
}
