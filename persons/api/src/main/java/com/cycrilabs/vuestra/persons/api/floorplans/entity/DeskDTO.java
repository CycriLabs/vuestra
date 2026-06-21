package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
public class DeskDTO extends BaseDTO {
    private UUID id;
    private String deskNumber;
    private Integer positionX;
    private Integer positionY;
    private UUID floorPlanId;
    private String description;
}
