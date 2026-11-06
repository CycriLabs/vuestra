package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Days on which a floor plan cannot be booked, both dates inclusive.
 */
@Getter
@Setter
public class FloorPlanClosureDTO extends BaseDTO {
    private UUID id;
    private UUID floorPlanId;
    private LocalDate from;
    private LocalDate until;
    private String reason;
}
