package com.cycrilabs.vuestra.properties.ext.entity;

import java.util.List;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

/**
 * New order of property definitions: all their keys, in the new order.
 */
@Getter
@Setter
public class PropertyDefinitionOrderDTO {
    @NotNull
    private List<String> keys;
}
