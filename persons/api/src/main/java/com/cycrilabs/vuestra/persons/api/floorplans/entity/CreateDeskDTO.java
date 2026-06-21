package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateDeskDTO {
    @NotBlank
    private String deskNumber;
    @NotNull
    private Integer positionX;
    @NotNull
    private Integer positionY;
    private String description;
}
