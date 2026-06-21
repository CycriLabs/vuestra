package com.cycrilabs.vuestra.accounting.api.categories.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.categories.control.ValidIcon;
import com.cycrilabs.vuestra.validation.constraints.HexCode;

@Getter
@Setter
@NoArgsConstructor
public class UpdateCategoryDTO {
    private String name;
    @HexCode
    private String color;
    @ValidIcon
    private String icon;
}
