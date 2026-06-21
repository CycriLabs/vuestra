package com.cycrilabs.vuestra.utility.strings;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import lombok.experimental.UtilityClass;

import com.github.slugify.Slugify;

/**
 * Utility class for slugifying strings.
 */
@UtilityClass
public class Slugifier {
    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd";

    private static String toShortDate(final LocalDateTime localDateTime) {
        return DateTimeFormatter.ofPattern(DATE_TIME_PATTERN).format(localDateTime);
    }

    /**
     * Slugifies a string.
     *
     * @param value
     *         the string to slugify
     * @return the slugified string
     */
    public static String slugify(final String value) {
        return Slugify.builder()
                .build()
                .slugify(value);
    }

    /**
     * Slugifies a string and prepends the current date.
     *
     * @param value
     *         the string to slugify
     * @param dateTime
     *         the date to prepend
     * @return the slugified string
     */
    public static String slugify(final String value, final LocalDateTime dateTime) {
        return slugify(Slugifier.toShortDate(dateTime) + "-" + value);
    }
}
