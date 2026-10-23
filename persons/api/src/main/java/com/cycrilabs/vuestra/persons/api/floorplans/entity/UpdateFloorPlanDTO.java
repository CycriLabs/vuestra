package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateFloorPlanDTO {
    @NotBlank
    private String name;
    @NotBlank
    private String building;
}
