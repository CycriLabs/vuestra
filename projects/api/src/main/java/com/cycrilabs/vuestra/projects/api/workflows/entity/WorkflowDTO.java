package com.cycrilabs.vuestra.projects.api.workflows.entity;

import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * DTO representing a workflow with its states and transitions.
 * <p>
 * Workflows define the lifecycle of issues through states and valid transitions between them.
 * Kanban boards use workflow states as columns, providing a visual representation of issue flow.
 */
@Getter
@Setter
public class WorkflowDTO extends BaseDTO {
    /**
     * Internal unique identifier of the workflow.
     */
    private UUID id;
    private String name;
    private String description;
    private boolean standard;
    /**
     * Whether the current user may attach the workflow to a project they may change; missing in
     * the response of the command that creates the workflow.
     */
    private Boolean attachable;
    private List<WorkflowStateDTO> states;
    private List<WorkflowTransitionDTO> transitions;
}
