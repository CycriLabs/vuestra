package com.cycrilabs.vuestra.projects.api.sprints.entity;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * A sprint of a project: a time-boxed iteration with a goal.
 */
@Getter
@Setter
public class SprintDTO extends BaseDTO {
    private UUID id;
    private String name;
    /**
     * Goal of the sprint.
     */
    private String goal;
    /**
     * First day of the sprint; may be unset while the sprint is planned.
     */
    private LocalDate startDate;
    /**
     * Last day of the sprint; may be unset while the sprint is planned.
     */
    private LocalDate endDate;
    private SprintState state;
    private UUID projectId;
}
