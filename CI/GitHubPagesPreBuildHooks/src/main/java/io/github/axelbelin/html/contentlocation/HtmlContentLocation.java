package io.github.axelbelin.html.contentlocation;

import java.util.Arrays;
import java.util.Optional;

public enum HtmlContentLocation implements Comparable<HtmlContentLocation> {
    BEFORE_HEAD("insert before <head>"),
    INSIDE_HEAD("insert inside <head>"),
    AFTER_HEAD("insert after </head>"),
    BEFORE_BODY("insert before <body>"),
    INSIDE_BODY("insert inside <body>"),
    AFTER_BODY("insert after </body>");

    private final String locationStr;

    HtmlContentLocation(String locationStr) {
        this.locationStr = locationStr;
    }

    static Optional<HtmlContentLocation> findLocation(String locationStr) {
        return Arrays.stream(values())
                .filter(location -> location.locationStr.equalsIgnoreCase(locationStr))
                .findFirst();
    }
}
