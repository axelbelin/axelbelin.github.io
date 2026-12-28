package io.github.axelbelin.html;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

public final class HtmlEditor {
    private final Path htmlFilePath;
    private final EditableHtmlFile editableFile;

    private HtmlEditor(Path htmlFilePath, EditableHtmlFile editableFile) {
        this.htmlFilePath = htmlFilePath;
        this.editableFile = editableFile;
    }

    private static EditableHtmlFile parseHtmlFile(Path htmlFilePath) throws IOException {
        var rawHtmlFileContent = Files.readString(htmlFilePath, StandardCharsets.UTF_8);
        return EditableHtmlFile.parseHtmlFile(rawHtmlFileContent);
    }

    private static Optional<HtmlContentLocation> parseContentLocation(EditableHtmlFile editableFile) {
        var otherNoTaggedContent = editableFile.noTaggedContent();
        return otherNoTaggedContent.lines()
                .findFirst()
                .map(EditableHtmlFile::parseHtmlComment)
                .map(HtmlContentLocation::findLocation)
                .filter(Optional::isPresent)
                .map(Optional::get);
    }

    public static HtmlEditor openHtmlFile(Path htmlFilePath) throws IOException {
        var editableFile = parseHtmlFile(Objects.requireNonNull(htmlFilePath));
        return new HtmlEditor(htmlFilePath, editableFile);
    }

    public void insertBeforeHeadTag(String rawHtmlFileContent) {
        editableFile.insertBeforeHeadTag(Objects.requireNonNull(rawHtmlFileContent));
    }

    public void mergeHtml(Path otherHtmlFilePath) throws IOException {
        var otherEditableFile = parseHtmlFile(Objects.requireNonNull(otherHtmlFilePath));

        parseContentLocation(otherEditableFile)
                // TODO merge other file into this current file ......
                .orElseThrow(
                        () -> new IllegalStateException("Invalid HTML content location in file : " + otherHtmlFilePath)
                );
    }

    public void save() throws IOException {
        var htmlFilePath = this.htmlFilePath;

        Files.deleteIfExists(htmlFilePath);

        Files.writeString(htmlFilePath, editableFile.content(), StandardCharsets.UTF_8);
    }
}
