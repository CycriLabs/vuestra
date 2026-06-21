package com.cycrilabs.vuestra.business.identifiers.api.definitions.entity;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.validator.constraints.Length;

@Getter
@Setter
public class CreateBusinessIdentifierDefinitionDTO {
    public static final int MAX_ID_LENGTH = 512;
    public static final int MAX_IDENTIFIER_LENGTH = 512;

    @NotBlank
    @Length(max = MAX_ID_LENGTH)
    private String patternId;
    @NotBlank
    @Length(max = MAX_IDENTIFIER_LENGTH)
    private String pattern;
    private double start = 0;
    private double step = 1;
    private String format;
    private String creator;
}
