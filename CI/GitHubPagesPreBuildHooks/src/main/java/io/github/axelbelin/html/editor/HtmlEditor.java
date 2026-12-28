package io.github.axelbelin.html.editor;

import io.github.axelbelin.html.HtmlContentLocation;
import io.github.axelbelin.html.parsing.EditableHtmlFile;
import io.github.axelbelin.html.parsing.HtmlContent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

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

    private static Stream<HtmlContentLocation> parseContentLocations(EditableHtmlFile editableFile) {
        return editableFile.commentStream()
                .map(HtmlContent.CommentContent::commentContent)
                .map(HtmlContentLocation::findLocation)
                .filter(Optional::isPresent)
                .map(Optional::get);
    }

    public static HtmlEditor openHtmlFile(Path htmlFilePath) throws IOException {
        var editableFile = parseHtmlFile(Objects.requireNonNull(htmlFilePath));
        return new HtmlEditor(htmlFilePath, editableFile);
    }

    public List<EditableHtmlFile> mergeHtml(Path otherHtmlFilePath) throws IOException {
        var otherEditableFile = parseHtmlFile(Objects.requireNonNull(otherHtmlFilePath));

        return parseContentLocations(otherEditableFile)
                .map(MergeAction::fromContentLocation)
                .map(mergeAction -> mergeAction.merge(editableFile, otherEditableFile))
                .toList();
    }

    public void save() throws IOException {
        var htmlFilePath = this.htmlFilePath;

        Files.deleteIfExists(htmlFilePath);

        Files.writeString(htmlFilePath, editableFile.contentToString(), StandardCharsets.UTF_8);
    }
}
