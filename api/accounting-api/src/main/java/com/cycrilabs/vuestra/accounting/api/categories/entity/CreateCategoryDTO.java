package com.cycrilabs.vuestra.accounting.api.categories.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.categories.control.ValidIcon;
import com.cycrilabs.vuestra.validation.constraints.HexCode;

@Getter
@Setter
@NoArgsConstructor
public class CreateCategoryDTO {
    @NotBlank
    private String name;
    @NotBlank
    @HexCode
    private String color;
    @NotNull
    @ValidIcon
    private String icon;
    @NotNull
    private String creator;
}
