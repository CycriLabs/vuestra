package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateFloorPlanDTO {
    @NotNull
    private UUID organizationId;
    @NotBlank
    private String name;
    @NotBlank
    private String building;
}
