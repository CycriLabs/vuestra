package com.cycrilabs.vuestra.notes.core.notes.control;

import java.util.regex.Pattern;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Derives the plain text representation of a note from its HTML content. The plain text is used
 * for searching and for excerpts.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NotePlainText {
    private static final Pattern SCRIPT_OR_STYLE =
            Pattern.compile("(?is)<(script|style)[^>]*>.*?</\\1\\s*>");
    private static final Pattern TAG = Pattern.compile("<[^>]*>");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s\\u00A0]+");

    /**
     * Strips all HTML tags, decodes the most common entities and collapses whitespace.
     *
     * @param html the HTML content, may be {@code null}
     * @return the plain text, {@code null} if the given content is {@code null}
     */
    public static String fromHtml(final String html) {
        if (html == null) {
            return null;
        }
        String text = SCRIPT_OR_STYLE.matcher(html).replaceAll(" ");
        text = TAG.matcher(text).replaceAll(" ");
        // &amp; is decoded last so that e.g. "&amp;lt;" results in "&lt;"
        text = text.replace("&nbsp;", " ")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&amp;", "&");
        return WHITESPACE.matcher(text).replaceAll(" ").trim();
    }
}
