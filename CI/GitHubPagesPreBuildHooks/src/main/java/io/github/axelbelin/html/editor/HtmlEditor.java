package io.github.axelbelin.html.editor;

import io.github.axelbelin.html.contentlocation.ContentLocationComment;
import io.github.axelbelin.html.parsing.EditableHtmlFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Objects;

public final class HtmlEditor {
    private final HashMap<Path, EditableHtmlFile> openedFiles = new HashMap<>();

    private static EditableHtmlFile parseHtmlFile(Path htmlFilePath) throws IOException {
        var rawHtmlFileContent = Files.readString(htmlFilePath, StandardCharsets.UTF_8);
        return EditableHtmlFile.parseHtmlFile(rawHtmlFileContent);
    }

    private EditableHtmlFile openHtmlFile(Path htmlFilePath) {
        return openedFiles.computeIfAbsent(
                htmlFilePath,
                _ -> {
                    try {
                        return parseHtmlFile(htmlFilePath);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
    }

    public void mergeHtml(Path receiverHtmlFilePath, Path supplierHtmlFilePath) throws IOException {
        Objects.requireNonNull(receiverHtmlFilePath);
        Objects.requireNonNull(supplierHtmlFilePath);

        var receiverEditableFile = openHtmlFile(receiverHtmlFilePath);
        var supplierEditableFile = openHtmlFile(supplierHtmlFilePath);

        var mergeActions = supplierEditableFile
                .contentLocationCommentStream()
                .map(ContentLocationComment::contentLocation)
                .map(MergeAction::fromContentLocation)
                .toList();

        mergeActions.forEach(mergeAction -> {
            var editableFile = mergeAction.merge(receiverEditableFile, supplierEditableFile);
            openedFiles.put(receiverHtmlFilePath, editableFile);
        });
    }

    public void deleteContentLocationComments(Path htmlFilePath) {
        var editableFile = openHtmlFile(Objects.requireNonNull(htmlFilePath));
        editableFile
                .contentLocationCommentStream()
                .toList()
                .forEach(editableFile::deleteContent);
    }

    public void save(Path htmlFilePath) throws IOException {
        var fileToSave = openedFiles.get(Objects.requireNonNull(htmlFilePath));
        if (fileToSave == null) {
            throw new IllegalStateException("File has not been modified : " + htmlFilePath);
        }

        var contentStr = fileToSave.contentToString();

        Files.deleteIfExists(htmlFilePath);

        Files.writeString(htmlFilePath, contentStr, StandardCharsets.UTF_8);
    }
}
