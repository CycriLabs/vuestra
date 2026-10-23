package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.List;

import lombok.Getter;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Exception thrown when an operation violates a rule of floor plans, desks or desk bookings. The
 * details carry an error code per violation, e.g. {@code DESK_NUMBER_DUPLICATE}.
 */
@Getter
public class InvalidFloorPlanException extends RuntimeException {
    private final List<APIErrorDetailDTO> details;

    public InvalidFloorPlanException(final List<APIErrorDetailDTO> details) {
        super(details.stream().map(APIErrorDetailDTO::getDetail).reduce((a, b) -> a + " " + b)
                .orElse("Invalid floor plan."));
        this.details = List.copyOf(details);
    }

    public InvalidFloorPlanException(final String errorCode, final String detail) {
        this(List.of(APIErrorDetailDTO.builder().errorCode(errorCode).detail(detail).build()));
    }
}
