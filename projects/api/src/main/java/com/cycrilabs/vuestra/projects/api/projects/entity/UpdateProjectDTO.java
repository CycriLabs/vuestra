package com.cycrilabs.vuestra.projects.api.projects.entity;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProjectDTO {
    private String title;
    private String description;
    private ProjectState state;
    private ProjectType type;
    private String manager;
    private LocalDate startDate;
    private LocalDate dueDate;
    private UUID workflowId;
    /**
     * Whether the project is planned in sprints (Scrum); {@code null} keeps the setting.
     */
    private Boolean scrumEnabled;
}
