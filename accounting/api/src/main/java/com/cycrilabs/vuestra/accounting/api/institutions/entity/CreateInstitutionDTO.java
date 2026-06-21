package com.cycrilabs.vuestra.accounting.api.institutions.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.validation.constraints.HexCode;

@Getter
@Setter
@NoArgsConstructor
public class CreateInstitutionDTO {
    @NotBlank
    private String name;
    @NotNull
    private InstitutionType type;
    @NotBlank
    @HexCode
    private String color;
    private String iconUrl;
    @NotNull
    private String creator;
}
