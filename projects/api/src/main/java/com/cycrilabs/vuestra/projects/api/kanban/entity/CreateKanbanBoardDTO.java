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
     * Filter string limiting which of the project's issues appear on this board at all. It uses
     * the syntax of swimlane filter strings: terms separated by whitespace, each of the form
     * {@code key:value[,value...]} with the keys {@code assignee}, {@code type} and
     * {@code priority}. An issue matches if it has one of the values of every term, e.g.
     * {@code assignee:jdoe priority:HIGH,URGENT type:BUG}. Keys, types and priorities are
     * case-insensitive, assignees are not, and each key may be used once. If null or blank,
     * all issues of the project appear on the board.
     */
    private String filterString;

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
