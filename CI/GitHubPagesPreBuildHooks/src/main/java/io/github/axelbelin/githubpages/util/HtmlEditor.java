package io.github.axelbelin.githubpages.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public final class HtmlEditor {
    private final Document dom;

    private HtmlParser(Document dom) {
        this.dom = dom;
    }

    public static HtmlParser fromHtmlFile(Path htmlFilePath) throws IOException {
        Objects.requireNonNull(htmlFilePath);
        var htmlFile = new File(htmlFilePath.toString());
        var dom = Jsoup.parse(htmlFile, "UTF-8");
        return new HtmlParser(dom);
    }

    // .......
}
