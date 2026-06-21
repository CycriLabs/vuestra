package com.cycrilabs.vuestra.persons.api.persons.entity;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
public class SettingsDTO extends BaseDTO {
    private String theme;
}
