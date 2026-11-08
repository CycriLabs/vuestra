package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    /**
     * Number of desks; parking spaces and meeting rooms are counted separately.
     */
    private long deskCount;
    private long parkingSpaceCount;
    private long meetingRoomCount;
    private long version;
    /**
     * Weekdays on which desks of the plan can be booked.
     */
    private Set<DayOfWeek> bookableWeekdays;
    /**
     * Share of the active desks that can be booked per half day; 100 is no cap.
     */
    private int capacityPercent;
    /**
     * Opening hours of the plan, in which meeting rooms can be booked.
     */
    private LocalTime opensAt;
    private LocalTime closesAt;
    /**
     * Teams whose members may book desks of the plan; everyone if empty.
     */
    private List<UUID> teamIds = List.of();
    /**
     * Whether employees outside the teams don't see the plan.
     */
    private boolean hiddenFromOthers;
    /**
     * Closures of the plan that end today or later, ordered by their start.
     */
    private List<FloorPlanClosureDTO> closures;
    /**
     * Full vx-floor-editor {@code FloorPlan} JSON.
     */
    private Map<String, Object> layout;
    private List<DeskDTO> desks;
}
