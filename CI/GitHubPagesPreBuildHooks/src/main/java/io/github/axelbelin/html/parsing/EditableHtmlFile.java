package io.github.axelbelin.html;

import io.github.axelbelin.html.parsing.HtmlRegex;

import java.util.Objects;

public final class EditableHtmlFile {
    private final StringBuilder content;

    private final String headTagContent; // FIXME no string !!
    private final String bodyTagContent; // FIXME no string !!
    private final String noTaggedContent; // FIXME no string !!

    private EditableHtmlFile(
            StringBuilder content, String headTagContent, String bodyTagContent, String noTaggedContent
    ) {
        this.content = content;
        this.headTagContent = headTagContent;
        this.bodyTagContent = bodyTagContent;
        this.noTaggedContent = noTaggedContent;
    }

    public static EditableHtmlFile parseHtmlFile(String rawHtmlFileContent) {
        Objects.requireNonNull(rawHtmlFileContent);

        var headTagContent = HtmlRegex.parseHeadTag(rawHtmlFileContent);
        var bodyTagContent = HtmlRegex.parseBodyTag(rawHtmlFileContent);
        var noTaggedContent = rawHtmlFileContent
                .replace(headTagContent, "")
                .replace(bodyTagContent, "");

        var sb = new StringBuilder();
        sb.append(noTaggedContent)
                .append(headTagContent)
                .append(bodyTagContent);

        return new EditableHtmlFile(sb, headTagContent, bodyTagContent, noTaggedContent);
    }

    public static String parseHtmlComment(String rawHtmlComment) {
        return "TODO"; // TODO ICICICI .....
    }

    public void insertBeforeHeadTag(String rawHtmlFileContent) {
        Objects.requireNonNull(rawHtmlFileContent);

        var content = this.content;

        content.setLength(0);

        content.append(noTaggedContent)
                .append(rawHtmlFileContent)
                .append("\n")
                .append(headTagContent)
                .append(bodyTagContent);
    }

    public void insertBeforeHeadTag(EditableHtmlFile otherHtmlFile) {
        insertBeforeHeadTag(Objects.requireNonNull(otherHtmlFile).content());
    }

    public String content() {
        return content.toString();
    }

    public String noTaggedContent() {
        return noTaggedContent;
    }
}
