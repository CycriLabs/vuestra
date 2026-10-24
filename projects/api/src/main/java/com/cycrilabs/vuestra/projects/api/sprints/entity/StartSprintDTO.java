package com.cycrilabs.vuestra.projects.api.sprints.entity;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for starting a planned sprint. The dates are required, the end date must not be before the
 * start date. A goal that is {@code null} keeps the goal of the sprint, a blank goal removes it.
 */
@Getter
@Setter
public class StartSprintDTO {
    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;
    private String goal;
}
