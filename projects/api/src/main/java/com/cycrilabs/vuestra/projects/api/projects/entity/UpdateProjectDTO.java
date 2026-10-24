package com.cycrilabs.vuestra.projects.api.projects.entity;

import java.time.LocalDateTime;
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
    private LocalDateTime startDate;
    private LocalDateTime dueDate;
    private UUID workflowId;
    /**
     * Whether the project is planned in sprints (Scrum); {@code null} keeps the setting.
     */
    private Boolean scrumEnabled;
}
