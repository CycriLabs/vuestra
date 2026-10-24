package com.cycrilabs.vuestra.projects.api.projects.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.validator.constraints.Length;

@Getter
@Setter
public class CreateProjectDTO {
    public static final int MAX_ID_LENGTH = 512;

    @Length(max = MAX_ID_LENGTH)
    private String issuePatternId;
    @NotBlank
    private String title;
    private String description;
    @NotNull
    private ProjectState state;
    @NotNull
    private ProjectType type;
    private String manager;
    private LocalDateTime startDate;
    private LocalDateTime dueDate;
    private UUID workflowId;
    @NotNull
    private String creator;
    /**
     * Whether the project is planned in sprints (Scrum).
     */
    private boolean scrumEnabled;
}
