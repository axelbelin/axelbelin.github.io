package io.github.axelbelin.html.editor;

import io.github.axelbelin.html.contentlocation.HtmlContentLocation;
import io.github.axelbelin.html.parsing.EditableHtmlFile;

import java.util.Arrays;
import java.util.function.BiConsumer;

enum MergeAction {
    BEFORE_HEAD(HtmlContentLocation.BEFORE_HEAD, EditableHtmlFile::insertBeforeHeadTag),
    INSIDE_HEAD(HtmlContentLocation.INSIDE_HEAD, (currentFile, otherFile) -> {}), // TODO
    AFTER_HEAD(HtmlContentLocation.AFTER_HEAD, (currentFile, otherFile) -> {}), // TODO

    BEFORE_BODY(HtmlContentLocation.BEFORE_BODY, (currentFile, otherFile) -> {}), // TODO
    INSIDE_BODY(HtmlContentLocation.INSIDE_BODY, (currentFile, otherFile) -> {}), // TODO
    AFTER_BODY(HtmlContentLocation.AFTER_BODY, (currentFile, otherFile) -> {}); // TODO

    private final HtmlContentLocation contentLocation;
    private final BiConsumer<EditableHtmlFile, EditableHtmlFile> mergeOperation;

    MergeAction(
            HtmlContentLocation contentLocation, BiConsumer<EditableHtmlFile, EditableHtmlFile> mergeOperation
    ) {
        this.contentLocation = contentLocation;
        this.mergeOperation = mergeOperation;
    }

    static MergeAction fromContentLocation(HtmlContentLocation contentLocation) {
        return Arrays.stream(values())
                .filter(mergeAction -> mergeAction.contentLocation.equals(contentLocation))
                .findFirst()
                .orElseThrow(
                        () -> new UnsupportedOperationException("Unhandled HTML content location : " + contentLocation)
                );
    }

    EditableHtmlFile merge(EditableHtmlFile currentHtmlFile, EditableHtmlFile otherHtmlFile) {
        mergeOperation.accept(currentHtmlFile, otherHtmlFile);
        return currentHtmlFile;
    }
}
