package com.cycrilabs.vuestra.accounting.api.tags.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.validation.constraints.HexCode;

@Getter
@Setter
@NoArgsConstructor
public class CreateTagDTO {
    @NotBlank
    private String name;
    @NotBlank
    @HexCode
    private String color;
    @NotNull
    private String creator;
}
