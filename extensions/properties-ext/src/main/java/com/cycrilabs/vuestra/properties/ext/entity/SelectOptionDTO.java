package com.cycrilabs.vuestra.properties.ext.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Option of a {@link PropertyType#SELECT} or {@link PropertyType#MULTI_SELECT} property. Values
 * store the option and never change; labels can be renamed.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SelectOptionDTO {
    /**
     * Value of the option; {@code null} when saving a new option, which then gets the slug of
     * its label.
     */
    @Size(max = PropertyLimits.MAX_KEY_LENGTH)
    private String value;
    @NotBlank
    @Size(max = PropertyLimits.MAX_NAME_LENGTH)
    private String label;
}
