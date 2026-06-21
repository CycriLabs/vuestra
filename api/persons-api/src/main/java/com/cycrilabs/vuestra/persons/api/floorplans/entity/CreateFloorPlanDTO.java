package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateFloorPlanDTO {
    @NotBlank
    private String officeName;
    @NotBlank
    private String buildingReference;
    private String backgroundImageUrl;
    @NotNull
    private UUID organizationId;
}
