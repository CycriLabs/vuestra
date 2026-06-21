package com.cycrilabs.vuestra.persons.api.persons.entity;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jax.rs.ext.base.BaseDTO;

@Getter
@Setter
public class SettingsDTO extends BaseDTO {
    private String theme;
}
