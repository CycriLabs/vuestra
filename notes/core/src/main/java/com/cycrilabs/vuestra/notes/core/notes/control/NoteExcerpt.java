package com.cycrilabs.vuestra.notes.core.notes.control;

import java.util.List;
import java.util.Locale;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Computes the excerpt of a note shown in lists.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NoteExcerpt {
    public static final int MAX_LENGTH = 240;
    /**
     * Number of characters shown before the first match of a search.
     */
    private static final int CONTEXT_BEFORE_MATCH = 60;
    private static final String ELLIPSIS = "…";

    /**
     * Creates an excerpt of at most {@value #MAX_LENGTH} characters. If search words are given
     * and one of them is found, the excerpt is a window around the first match; otherwise it is
     * the beginning of the text.
     *
     * @param plainText the plain text of the note, may be {@code null}
     * @param searchWords lower-cased search words, may be empty
     * @return the excerpt, never {@code null}
     */
    public static String of(final String plainText, final List<String> searchWords) {
        if (plainText == null || plainText.isEmpty()) {
            return "";
        }
        final int matchIndex = findFirstMatch(plainText, searchWords);
        if (plainText.length() <= MAX_LENGTH && matchIndex < 0) {
            return plainText;
        }

        int start = matchIndex < 0 ? 0 : Math.max(0, matchIndex - CONTEXT_BEFORE_MATCH);
        int end = Math.min(plainText.length(), start + MAX_LENGTH);
        // use the full window if the match is close to the end of the text
        start = Math.max(0, Math.min(start, end - MAX_LENGTH));

        final boolean prefix = start > 0;
        final boolean suffix = end < plainText.length();
        if (prefix) {
            start += ELLIPSIS.length();
        }
        if (suffix) {
            end -= ELLIPSIS.length();
        }
        return (prefix ? ELLIPSIS : "") + plainText.substring(start, end).strip()
                + (suffix ? ELLIPSIS : "");
    }

    private static int findFirstMatch(final String plainText, final List<String> searchWords) {
        if (searchWords == null || searchWords.isEmpty()) {
            return -1;
        }
        final String haystack = plainText.toLowerCase(Locale.ROOT);
        int first = -1;
        for (final String word : searchWords) {
            final int index = haystack.indexOf(word);
            if (index >= 0 && (first < 0 || index < first)) {
                first = index;
            }
        }
        return first;
    }
}
