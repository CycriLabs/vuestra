package com.cycrilabs.vuestra.business.identifiers.api.definitions.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.validator.constraints.Length;

@Getter
@Setter
public class CreateBusinessIdentifierDefinitionDTO {
    public static final int MAX_ID_LENGTH = 512;
    public static final int MAX_IDENTIFIER_LENGTH = 512;
    public static final int MAX_FORMAT_LENGTH = 255;

    @NotBlank
    @Length(max = MAX_ID_LENGTH)
    private String patternId;
    /**
     * Layout of the identifiers: {@code <number>} is replaced by the number, any other
     * {@code <...>} by the creation date in that {@link java.time.format.DateTimeFormatter}
     * pattern, e.g. {@code MY-KEY-<yyyy>-<number>}. Without {@code <number>}, {@code -<number>}
     * is appended. The number restarts at {@link #start} when the date part changes.
     */
    @NotBlank
    @Length(max = MAX_IDENTIFIER_LENGTH)
    private String pattern;
    private long start = 0;
    @Positive
    private long step = 1;
    /**
     * {@link java.util.Formatter} format of the number, e.g. {@code %04d}; {@code %d} if empty.
     */
    @Length(max = MAX_FORMAT_LENGTH)
    private String format;
    private String creator;
}
