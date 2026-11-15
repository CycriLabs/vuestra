package com.cycrilabs.vuestra.properties.ext.entity;

import java.math.BigDecimal;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Definition of a user-defined property. Type-specific settings are only set for their types:
 * {@code min}, {@code max}, {@code step} and {@code unit} for numbers, {@code maxLength} for
 * texts, {@code rows} for text areas and {@code options} for selections.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class PropertyDefinitionDTO {
    /**
     * Identifies the property and its values; the slug of the name at creation, never changed.
     */
    private String key;
    private String name;
    private String description;
    private PropertyType type;
    private boolean required;
    private String placeholder;
    private Object defaultValue;
    /**
     * Position in the list of definitions, starting at 0.
     */
    private int position;
    private BigDecimal min;
    private BigDecimal max;
    private BigDecimal step;
    private String unit;
    private Integer maxLength;
    private Integer rows;
    private List<SelectOptionDTO> options;
}
