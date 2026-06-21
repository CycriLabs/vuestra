package com.cycrilabs.vuestra.accounting.api.institutions.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.validation.constraints.HexCode;

@Getter
@Setter
@NoArgsConstructor
public class UpdateInstitutionDTO {
    private String name;
    private InstitutionType type;
    @HexCode
    private String color;
    private String iconUrl;
}
