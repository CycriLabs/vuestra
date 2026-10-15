package com.cycrilabs.vuestra.projects.api.kanban.entity;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for creating a new Kanban board.
 */
@Getter
@Setter
public class CreateKanbanBoardDTO {
    /**
     * Name of the Kanban board.
     */
    @NotBlank
    private String name;

    /**
     * Description of the board purpose.
     */
    private String description;

    /**
     * Reference to the workflow whose states are used as board columns. Must be the workflow of
     * the project.
     */
    @NotNull
    private UUID workflowId;

    /**
     * List of workflow state IDs that should be visible as columns on this board. The states
     * must belong to the workflow of the project. If null or empty, all workflow states are shown.
     */
    private List<UUID> visibleStateIds;

    /**
     * List of column settings, such as WIP limits, of this board. The states must belong to the
     * workflow of the project and may each be listed once. Columns without settings have no WIP
     * limit.
     */
    private List<@Valid KanbanBoardColumnSettingDTO> columnSettings;

    /**
     * List of swimlane configurations for this board.
     */
    private List<@Valid CreateKanbanBoardSwimlaneDTO> swimlanes;
}
