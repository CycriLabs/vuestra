package com.cycrilabs.vuestra.projects.api.kanban.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO representing the settings of a Kanban board column. A column is a state of the workflow of
 * the board's project.
 */
@Getter
@Setter
public class KanbanBoardColumnSettingDTO {
    /**
     * Reference to the workflow state of the column. The state must belong to the workflow of the
     * project.
     */
    @NotNull
    private UUID stateId;

    /**
     * Maximum number of issues the column should hold (work in progress limit). The limit is
     * informational only: moves exceeding it are not rejected. If null, the column has no limit.
     */
    @Positive
    private Integer wipLimit;
}
