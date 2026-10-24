package com.cycrilabs.vuestra.projects.api.workflows.entity;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for creating a new workflow state.
 * The position field is used for ordering states in UI displays such as Kanban boards.
 * The category tells whether issues in the state are to do, in progress or done.
 */
@Getter
@Setter
public class CreateWorkflowStateDTO {
    @NotBlank
    private String name;
    private String description;
    private String color;
    private Integer position;
    /**
     * Category of the state: whether its issues are to do, in progress or done. Defaults to
     * {@link WorkflowStateCategory#TODO}.
     */
    private WorkflowStateCategory category;
}
