package io.github.axelbelin.githubpages.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public final class HtmlEditor {
    private final Path htmlFilePath;
    private final Document dom;

    private HtmlEditor(Path htmlFilePath, Document dom) {
        this.htmlFilePath = htmlFilePath;
        this.dom = dom;
    }

    public static HtmlEditor parseHtmlFile(Path htmlFilePath) throws IOException {
        Objects.requireNonNull(htmlFilePath);

        var htmlFile = Files.readString(htmlFilePath);

        var dom = Jsoup.parse(htmlFile, "UTF-8");

        return new HtmlEditor(htmlFilePath, dom);
    }

    // FIXME HtmlContent instead of String rawText
    public void insertBeforeHeadTag(String rawText) {
        var head = dom.selectFirst("head");
        head = head == null ? dom.head() : head;
        head.before(rawText + "\n");
    }

    public void save() throws IOException {
        var htmlFilePath = this.htmlFilePath;

        Files.deleteIfExists(htmlFilePath);

        Files.writeString(htmlFilePath, dom.outerHtml()); // FIXME ICICICI write raw content without formatting HTML dom .......
    }
}
