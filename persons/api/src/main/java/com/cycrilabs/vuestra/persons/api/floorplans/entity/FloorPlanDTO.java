package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Floor plan of an organization. Lists of floor plans leave out {@link #layout} and
 * {@link #desks}; {@link #floors} summarizes the floors of the layout.
 */
@Getter
@Setter
public class FloorPlanDTO extends BaseDTO {
    private UUID id;
    private UUID organizationId;
    private String name;
    private String building;
    private List<FloorDTO> floors;
    private long deskCount;
    private long version;
    /**
     * Full vx-floor-editor {@code FloorPlan} JSON.
     */
    private Map<String, Object> layout;
    private List<DeskDTO> desks;
}
