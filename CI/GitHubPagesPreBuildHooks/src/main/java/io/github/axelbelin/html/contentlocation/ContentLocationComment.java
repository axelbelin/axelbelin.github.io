package io.github.axelbelin.html.contentlocation;

import io.github.axelbelin.html.parsing.HtmlContent;

import java.util.Objects;
import java.util.Optional;

public record ContentLocationComment(
        HtmlContentLocation contentLocation, int startIndex, String content, int endIndex
) implements HtmlContent.CommentContent {
    public static Optional<ContentLocationComment> parse(int startIndex, String content, int endIndex) {
        Objects.requireNonNull(content);
        Objects.checkIndex(startIndex, endIndex);

        var comment = new Comment(startIndex, content, endIndex);
        return HtmlContentLocation.findLocation(comment.commentContent())
                .map(
                        contentLocation ->
                                new ContentLocationComment(contentLocation, startIndex, content, endIndex)
                );
    }
}
