package io.github.axelbelin.html.parsing;

import java.util.regex.Pattern;

enum HtmlRegexString {
    HEAD_TAG("head"),
    BODY_TAG("body"),
    ANY_CHARACTER(".*"),
    TAG_REGEX("<%1s\\b[^>]*>(.*?)</%2s\\s*>"),
    START_COMMENT("<!--"),
    END_COMMENT("-->"),
    COMMENT_REGEX_STR("%1s(.*?)%2s");

    final static Pattern ANY_CHARACTER_REGEX = Pattern.compile(
            ANY_CHARACTER.str,
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE
    );
    final static Pattern HEAD_TAG_REGEX = Pattern.compile(
            TAG_REGEX.str.formatted(HEAD_TAG.str, HEAD_TAG.str),
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE
    );
    final static Pattern BODY_TAG_REGEX = Pattern.compile(
            TAG_REGEX.str.formatted(BODY_TAG.str, BODY_TAG.str),
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE
    );
    final static Pattern COMMENT_REGEX = Pattern.compile(
            COMMENT_REGEX_STR.str.formatted(START_COMMENT.str, END_COMMENT.str),
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE
    );

    private final String str;

    HtmlRegexString(String str) {
        this.str = str;
    }

    String value() {
        return str;
    }
}
