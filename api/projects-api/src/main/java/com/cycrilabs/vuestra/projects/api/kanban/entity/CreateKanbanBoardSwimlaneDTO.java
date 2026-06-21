package com.cycrilabs.vuestra.projects.api.kanban.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for creating a swimlane on a Kanban board.
 */
@Getter
@Setter
public class CreateKanbanBoardSwimlaneDTO {
    /**
     * Name of the swimlane.
     */
    @NotBlank
    private String name;

    /**
     * Filter string to determine which issues appear in this swimlane.
     * The format of the filter string is implementation-specific.
     * Example values: "assignee:john", "priority:HIGH", "type:BUG"
     */
    @NotBlank
    private String filterString;

    /**
     * Position/order of the swimlane on the board (for display ordering).
     */
    private Integer position;
}
