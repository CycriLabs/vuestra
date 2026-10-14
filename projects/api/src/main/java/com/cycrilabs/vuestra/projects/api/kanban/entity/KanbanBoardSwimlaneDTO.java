package com.cycrilabs.vuestra.projects.api.kanban.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * DTO representing a swimlane configuration for a Kanban board.
 * Swimlanes are horizontal sections that group issues based on filter criteria.
 */
@Getter
@Setter
public class KanbanBoardSwimlaneDTO extends BaseDTO {
    /**
     * Unique identifier of the swimlane.
     */
    private UUID id;

    /**
     * Name of the swimlane.
     */
    private String name;

    /**
     * Filter string to determine which issues appear in this swimlane.
     * The format of the filter string is implementation-specific.
     * Example values: "assignee:john", "priority:HIGH", "type:BUG"
     */
    private String filterString;

    /**
     * Position/order of the swimlane on the board (for display ordering).
     */
    private Integer position;
}
