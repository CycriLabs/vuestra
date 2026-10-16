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
     * Filter string limiting which of the project's issues appear on this board at all. It uses
     * the syntax of swimlane filter strings: terms separated by whitespace, each of the form
     * {@code key:value[,value...]} with the keys {@code assignee}, {@code type} and
     * {@code priority}. An issue matches if it has one of the values of every term, e.g.
     * {@code assignee:jdoe priority:HIGH,URGENT type:BUG}. Keys, types and priorities are
     * case-insensitive, assignees are not, and each key may be used once. If null, the
     * filter string is kept; if blank, the filter is removed and all issues of the project
     * appear on the board.
     */
    private String filterString;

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
