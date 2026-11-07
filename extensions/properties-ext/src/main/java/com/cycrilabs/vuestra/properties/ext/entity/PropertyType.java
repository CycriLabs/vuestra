package com.cycrilabs.vuestra.properties.ext.entity;

/**
 * Type of a user-defined property, which determines the values it holds:
 * <ul>
 *     <li>{@link #TEXT}, {@link #TEXTAREA}, {@link #URL}: a text</li>
 *     <li>{@link #NUMBER}, {@link #RANGE}: a number</li>
 *     <li>{@link #DATE}: an ISO date ({@code yyyy-MM-dd})</li>
 *     <li>{@link #CHECKBOX}: a boolean</li>
 *     <li>{@link #COLOR}: a hex color ({@code #rrggbb})</li>
 *     <li>{@link #SELECT}: the value of one of the options</li>
 *     <li>{@link #MULTI_SELECT}: a list of option values</li>
 * </ul>
 */
public enum PropertyType {
    TEXT,
    TEXTAREA,
    NUMBER,
    RANGE,
    DATE,
    CHECKBOX,
    COLOR,
    SELECT,
    MULTI_SELECT,
    URL;

    /**
     * Whether the type holds a number and supports {@code min}, {@code max}, {@code step} and
     * {@code unit}.
     */
    public boolean isNumeric() {
        return this == NUMBER || this == RANGE;
    }

    /**
     * Whether the type holds option values and needs {@code options}.
     */
    public boolean hasOptions() {
        return this == SELECT || this == MULTI_SELECT;
    }
}
