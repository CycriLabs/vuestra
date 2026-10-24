package com.cycrilabs.vuestra.projects.api.workflows.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * DTO representing a workflow state.
 * Workflow states represent stages in an issue lifecycle and are displayed as
 * columns in Kanban boards, ordered by the position field.
 */
@Getter
@Setter
public class WorkflowStateDTO extends BaseDTO {
    /**
     * Internal unique identifier of the workflow state, referenced by transitions.
     */
    private UUID id;
    private String name;
    private String description;
    /**
     * Color for visual representation. Accepts hex codes with '#' prefix (e.g., "#FF5733")
     * or standard CSS color names (e.g., "blue", "red").
     */
    private String color;
    /**
     * Position for ordering in Kanban board columns.
     * Lower values appear first (leftmost).
     */
    private Integer position;
    /**
     * Category of the state: whether its issues are to do, in progress or done.
     */
    private WorkflowStateCategory category;
}
