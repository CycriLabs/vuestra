package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateDeskDTO {
    private String deskNumber;
    private Integer positionX;
    private Integer positionY;
    private String description;
}
