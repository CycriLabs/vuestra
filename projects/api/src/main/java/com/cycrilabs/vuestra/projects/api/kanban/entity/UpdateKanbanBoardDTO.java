package com.cycrilabs.vuestra.projects.api.kanban.entity;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for updating a Kanban board configuration.
 * The swimlanes list replaces the existing swimlanes:
 * - Swimlanes with an id will be updated
 * - Swimlanes without an id will be created
 * - Existing swimlanes not in the list will be deleted
 */
@Getter
@Setter
public class UpdateKanbanBoardDTO {
    /**
     * Name of the Kanban board.
     */
    private String name;

    /**
     * Description of the board purpose.
     */
    private String description;

    /**
     * List of workflow state IDs that should be visible as columns on this board. The states
     * must belong to the workflow of the project. If null, the visible states are kept; if
     * empty, all workflow states are shown.
     */
    private List<UUID> visibleStateIds;

    /**
     * List of column settings, such as WIP limits, of this board. The states must belong to the
     * workflow of the project and may each be listed once. If null, the column settings are kept;
     * otherwise the provided list replaces the existing column settings.
     */
    private List<@Valid KanbanBoardColumnSettingDTO> columnSettings;

    /**
     * List of swimlane configurations for this board.
     * The provided list replaces existing swimlanes.
     */
    private List<UpdateKanbanBoardSwimlaneDTO> swimlanes;
}
