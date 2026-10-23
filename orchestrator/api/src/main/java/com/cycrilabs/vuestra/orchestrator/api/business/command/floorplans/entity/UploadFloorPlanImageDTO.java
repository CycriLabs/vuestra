package com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * Meta data of a floor plan background image; the display name defaults to the file name.
 */
@Getter
@Setter
public class UploadFloorPlanImageDTO {
    private String displayName;
}
