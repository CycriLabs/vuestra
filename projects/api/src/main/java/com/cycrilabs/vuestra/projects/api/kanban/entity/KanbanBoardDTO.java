package com.cycrilabs.vuestra.projects.api.kanban.entity;

import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * DTO representing a Kanban board linked to a project and workflow.
 * The board displays workflow states as columns and can define swimlanes
 * based on filter criteria.
 */
@Getter
@Setter
public class KanbanBoardDTO extends BaseDTO {
    /**
     * Unique identifier of the Kanban board.
     */
    private UUID id;

    /**
     * Name of the Kanban board.
     */
    private String name;

    /**
     * Description of the board purpose.
     */
    private String description;

    /**
     * Filter string limiting which of the project's issues appear on this board at all, using
     * the syntax of swimlane filter strings. If null, all issues of the project appear on the
     * board.
     */
    private String filterString;

    /**
     * Reference to the workflow whose states are used as board columns, always the current
     * workflow of the project.
     */
    private UUID workflowId;

    /**
     * Reference to the project this board belongs to.
     */
    private UUID projectId;

    /**
     * List of workflow state IDs that should be visible as columns on this board.
     * If null or empty, all workflow states are shown.
     */
    private List<UUID> visibleStateIds;

    /**
     * List of column settings, such as WIP limits, of this board. Columns without settings have
     * no WIP limit.
     */
    private List<KanbanBoardColumnSettingDTO> columnSettings;

    /**
     * List of swimlane configurations for this board.
     * Swimlanes are horizontal sections that group issues based on filter criteria.
     */
    private List<KanbanBoardSwimlaneDTO> swimlanes;
}
