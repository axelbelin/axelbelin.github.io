package io.github.axelbelin.html.parsing;

import io.github.axelbelin.html.contentlocation.ContentLocationComment;
import io.github.axelbelin.html.contentlocation.HtmlContentLocation;

import java.util.Comparator;
import java.util.Objects;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class EditableHtmlFile {
    private static final String LINE_SEPARATOR = "\n";

    private final TreeMap<HtmlContentLocation, TreeSet<HtmlContent>> orderedContent = new TreeMap<>();

    private Stream<HtmlContent> contentStream() {
        return orderedContent.entrySet().stream()
                .flatMap(entry -> entry.getValue().stream());
    }

    private <T extends HtmlContent> Stream<T> contentStream(Class<T> contentTypeFilter) {
        return contentStream()
                .filter(contentTypeFilter::isInstance)
                .map(contentTypeFilter::cast);
    }

    void insertContent(HtmlContentLocation location, HtmlContent content) {
        orderedContent.compute(
                location,
                (_, oldContent) -> {
                    var newContent = oldContent;
                    if (oldContent == null) {
                        newContent = new TreeSet<>(Comparator.comparingInt(HtmlContent::startIndex).thenComparingInt(HtmlContent::endIndex)); // FIXME et le end index ?????? ==> A REVOIR
                    }

                    newContent.add(content);
                    return newContent;
                });
    }

    void insertContent(HtmlContentLocation location, EditableHtmlFile htmlFileToInsert) {
        htmlFileToInsert.orderedContent.values()
                .forEach(
                        otherValues ->
                                otherValues
                                        .forEach(otherValue -> insertContent(location, otherValue))
                );
    }

    public static EditableHtmlFile parseHtmlFile(String rawHtmlFileContent) {
        Objects.requireNonNull(rawHtmlFileContent);
        var htmlFile = new EditableHtmlFile();
        HtmlRegex.parseHtmlFile(rawHtmlFileContent, htmlFile);
        return htmlFile;
    }

    public void insertBeforeHeadTag(EditableHtmlFile htmlFileToInsert) {
        insertContent(HtmlContentLocation.BEFORE_HEAD, htmlFileToInsert);
    }

    public void deleteContent(HtmlContent content) {
        Objects.requireNonNull(content);

        var orderedContentSet = orderedContent.values()
                .stream()
                .filter(set -> set.contains(content))
                .findFirst();

        orderedContentSet.ifPresent(set -> set.remove(content));
    }

    public Stream<ContentLocationComment> contentLocationCommentStream() {
        return contentStream(ContentLocationComment.class);
    }

    public String contentToString() {
        return contentStream()
                .map(HtmlContent::content)
                .collect(Collectors.joining(LINE_SEPARATOR));
    }
}
