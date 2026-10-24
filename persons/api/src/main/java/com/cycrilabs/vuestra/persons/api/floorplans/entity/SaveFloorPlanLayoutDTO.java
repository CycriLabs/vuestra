package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.Map;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

/**
 * Layout of a floor plan to save. Bookable desks are the markers with a {@code data.desk} payload,
 * e.g. {@code { "desk": { "number": "A-12", "description": "Window seat", "active": true } }}.
 */
@Getter
@Setter
public class SaveFloorPlanLayoutDTO {
    /**
     * Full vx-floor-editor {@code FloorPlan} JSON.
     */
    @NotNull
    private Map<String, Object> layout;
    /**
     * Version of the floor plan the layout is based on.
     */
    @NotNull
    private Long version;
}
