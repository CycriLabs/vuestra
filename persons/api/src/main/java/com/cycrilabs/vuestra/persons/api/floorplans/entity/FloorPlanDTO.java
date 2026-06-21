package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
public class FloorPlanDTO extends BaseDTO {
    private UUID id;
    private String officeName;
    private String buildingReference;
    private String backgroundImageUrl;
    private UUID organizationId;
    private List<DeskDTO> desks;
}
