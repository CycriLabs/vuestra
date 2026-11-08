package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Bookable desk of a floor plan, linked to a marker of the layout.
 */
@Getter
@Setter
public class DeskDTO extends BaseDTO {
    private UUID id;
    private UUID floorPlanId;
    private String markerId;
    private String floorId;
    private String number;
    private String description;
    private boolean active;
    private DeskType type = DeskType.DESK;
    /**
     * Seats of a meeting room; {@code null} for other types.
     */
    private Integer capacity;
    /**
     * Values of the desk properties by key.
     */
    private Map<String, Object> properties = Map.of();
    /**
     * Teams whose members may book the desk, in addition to the teams of the floor plan.
     */
    private List<UUID> teamIds = List.of();
}
