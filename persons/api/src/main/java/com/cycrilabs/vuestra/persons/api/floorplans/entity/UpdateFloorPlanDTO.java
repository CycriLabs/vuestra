package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateFloorPlanDTO {
    private String officeName;
    private String buildingReference;
    private String backgroundImageUrl;
}
