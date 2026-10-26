package com.cycrilabs.vuestra.attachments.core.attachments.control;

import java.util.Collection;
import java.util.Locale;
import java.util.Objects;
import java.util.SortedSet;
import java.util.TreeSet;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Normalizes tags: trimmed, leading '#' removed, lower-cased, at most {@value #MAX_LENGTH}
 * characters, blank tags dropped and duplicates removed.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TagNormalizer {
    public static final int MAX_LENGTH = 64;

    /**
     * Normalizes a single tag.
     *
     * @param tag the raw tag, may be {@code null}
     * @return the normalized tag or {@code null} if the tag is blank
     */
    public static String normalize(final String tag) {
        if (tag == null) {
            return null;
        }
        String result = tag.trim();
        while (result.startsWith("#")) {
            result = result.substring(1);
        }
        result = result.trim().toLowerCase(Locale.ROOT);
        if (result.length() > MAX_LENGTH) {
            result = result.substring(0, MAX_LENGTH).trim();
        }
        return result.isEmpty() ? null : result;
    }

    /**
     * Normalizes all given tags.
     *
     * @param tags the raw tags, may be {@code null}
     * @return the distinct normalized tags in alphabetical order
     */
    public static SortedSet<String> normalize(final Collection<String> tags) {
        final SortedSet<String> result = new TreeSet<>();
        if (tags == null) {
            return result;
        }
        tags.stream()
                .map(TagNormalizer::normalize)
                .filter(Objects::nonNull)
                .forEach(result::add);
        return result;
    }
}
