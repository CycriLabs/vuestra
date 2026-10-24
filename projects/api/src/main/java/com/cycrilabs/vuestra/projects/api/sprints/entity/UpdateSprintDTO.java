package com.cycrilabs.vuestra.projects.api.sprints.entity;

import java.time.LocalDate;

import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for updating a planned or active sprint. Fields that are {@code null} are kept, a blank goal
 * removes the goal. The end date must not be before the start date.
 */
@Getter
@Setter
public class UpdateSprintDTO {
    @Size(max = SprintConstants.MAX_NAME_LENGTH)
    private String name;
    private String goal;
    private LocalDate startDate;
    private LocalDate endDate;
}
