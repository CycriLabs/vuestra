package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateFloorPlanDTO {
    @NotBlank
    private String name;
    @NotBlank
    private String building;
    /**
     * Weekdays on which desks of the plan can be booked; {@code null} keeps the current ones, or
     * all weekdays for a new plan.
     */
    @Size(min = 1)
    private Set<DayOfWeek> bookableWeekdays;
    /**
     * Share of the active desks that can be booked per half day, where 100 is no cap;
     * {@code null} keeps the current one, or no cap for a new plan.
     */
    @Min(1)
    @Max(100)
    private Integer capacityPercent;
    /**
     * When meeting rooms of the plan can be booked from; {@code null} keeps the current time, or
     * 07:00 for a new plan.
     */
    private LocalTime opensAt;
    /**
     * When meeting room bookings of the plan end at the latest, after {@link #opensAt};
     * {@code null} keeps the current time, or 20:00 for a new plan.
     */
    private LocalTime closesAt;
    /**
     * Teams of the organization whose members may book desks of the plan, empty for everyone;
     * {@code null} keeps the current ones.
     */
    private Set<UUID> teamIds;
    /**
     * Whether employees outside the teams don't see the plan; {@code null} keeps the current
     * setting.
     */
    private Boolean hiddenFromOthers;
}
