package io.github.axelbelin.html.parsing;

record HtmlLine(int startLine, String content, int endLine) {
    HtmlLine(int line, String content) {
        this(line, content, line);
    }
}
