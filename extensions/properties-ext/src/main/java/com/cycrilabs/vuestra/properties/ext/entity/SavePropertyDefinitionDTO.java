package com.cycrilabs.vuestra.properties.ext.entity;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

/**
 * A property definition to create or update. The key is created from the name and the position
 * is the end of the list; both cannot be set. Settings that don't apply to the type are ignored.
 */
@Getter
@Setter
public class SavePropertyDefinitionDTO {
    @NotBlank
    @Size(max = PropertyLimits.MAX_NAME_LENGTH)
    private String name;
    @Size(max = PropertyLimits.MAX_DESCRIPTION_LENGTH)
    private String description;
    /**
     * Type of the property; it cannot be changed after creation.
     */
    @NotNull
    private PropertyType type;
    private boolean required;
    @Size(max = PropertyLimits.MAX_DESCRIPTION_LENGTH)
    private String placeholder;
    /**
     * Default value, which must be a valid value of the property.
     */
    private Object defaultValue;
    private BigDecimal min;
    private BigDecimal max;
    private BigDecimal step;
    @Size(max = PropertyLimits.MAX_UNIT_LENGTH)
    private String unit;
    @Min(1)
    @Max(PropertyLimits.MAX_TEXTAREA_LENGTH)
    private Integer maxLength;
    @Min(1)
    @Max(50)
    private Integer rows;
    /**
     * Options of select properties, in their order. Options without value are new; options
     * left out are removed.
     */
    @Valid
    @Size(max = PropertyLimits.MAX_OPTIONS)
    private List<SelectOptionDTO> options;
}
