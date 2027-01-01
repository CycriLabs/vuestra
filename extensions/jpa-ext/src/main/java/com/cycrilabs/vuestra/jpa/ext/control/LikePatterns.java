package com.cycrilabs.vuestra.jpa.ext.control;

/**
 * Patterns for the SQL operator {@code LIKE} from texts that users enter. The texts match
 * literally: the wildcards {@code %} and {@code _} and the escape character itself are escaped with
 * {@link #ESCAPE}, which has to be passed to the query together with the pattern. The case stays;
 * for a search that ignores it, column and text have to be converted to lower case.
 */
public final class LikePatterns {
    public static final char ESCAPE = '\\';

    private LikePatterns() {
    }

    /**
     * The pattern for values that contain the text.
     */
    public static String contains(final String text) {
        return "%" + escape(text) + "%";
    }

    /**
     * The pattern for values that start with the text.
     */
    public static String startsWith(final String text) {
        return escape(text) + "%";
    }

    private static String escape(final String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
