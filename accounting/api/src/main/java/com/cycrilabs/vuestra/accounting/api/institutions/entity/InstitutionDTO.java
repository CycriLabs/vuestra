package com.cycrilabs.vuestra.accounting.api.institutions.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class InstitutionDTO extends BaseDTO {
    private UUID id;
    private String name;
    private InstitutionType type;
    private String color;
    private String iconUrl;
}
