package com.cycrilabs.vuestra.jpa.ext.control;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Splits the input of a full text search into the words that each have to match, e.g. with a
 * pattern of {@link LikePatterns}.
 */
public final class SearchTerms {
    private SearchTerms() {
    }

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
}
