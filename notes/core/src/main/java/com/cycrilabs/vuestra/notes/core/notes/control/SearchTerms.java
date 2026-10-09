package com.cycrilabs.vuestra.notes.core.notes.control;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Helper for the full text search on notes using SQL LIKE patterns.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SearchTerms {
    public static final char ESCAPE = '\\';

    /**
     * Splits the search input into distinct lower-cased words.
     *
     * @param search the search input, may be {@code null}
     * @return the words, never {@code null}
     */
    public static List<String> words(final String search) {
        if (search == null || search.isBlank()) {
            return List.of();
        }
        return Arrays.stream(search.trim().toLowerCase(Locale.ROOT).split("\\s+"))
                .filter(word -> !word.isEmpty())
                .distinct()
                .toList();
    }

    /**
     * Creates a "contains" LIKE pattern for the given word with {@code %}, {@code _} and the
     * escape character itself escaped by {@value #ESCAPE}.
     *
     * @param word the word to search for
     * @return the LIKE pattern
     */
    public static String containsPattern(final String word) {
        final StringBuilder pattern = new StringBuilder("%");
        for (final char c : word.toCharArray()) {
            if (c == '%' || c == '_' || c == ESCAPE) {
                pattern.append(ESCAPE);
            }
            pattern.append(c);
        }
        return pattern.append('%').toString();
    }
}
