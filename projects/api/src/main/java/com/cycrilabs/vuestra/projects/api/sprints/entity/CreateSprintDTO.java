package com.cycrilabs.vuestra.projects.api.sprints.entity;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for creating a sprint. New sprints are planned. The dates are optional until the sprint is
 * started; if both are given, the end date must not be before the start date.
 */
@Getter
@Setter
public class CreateSprintDTO {
    @NotBlank
    @Size(max = SprintConstants.MAX_NAME_LENGTH)
    private String name;
    private String goal;
    private LocalDate startDate;
    private LocalDate endDate;
}
