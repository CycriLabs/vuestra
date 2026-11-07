package com.cycrilabs.vuestra.properties.ext.entity;

/**
 * Limits of property definitions and values.
 */
public final class PropertyLimits {
    public static final int MAX_KEY_LENGTH = 100;
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_DESCRIPTION_LENGTH = 255;
    public static final int MAX_UNIT_LENGTH = 20;
    public static final int MAX_OPTIONS = 100;
    /**
     * Maximum length of {@link PropertyType#TEXT} values without own {@code maxLength}.
     */
    public static final int MAX_TEXT_LENGTH = 255;
    public static final int MAX_TEXTAREA_LENGTH = 10_000;
    public static final int MAX_URL_LENGTH = 2_048;

    private PropertyLimits() {
    }
}
