package com.cycrilabs.vuestra.projects.api.kanban.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO for updating a swimlane configuration.
 */
@Getter
@Setter
public class UpdateKanbanBoardSwimlaneDTO {
    /**
     * Unique identifier of an existing swimlane to update.
     * If null, this represents a new swimlane to be created.
     */
    private UUID id;

    /**
     * Name of the swimlane.
     */
    private String name;

    /**
     * Filter string to determine which issues appear in this swimlane.
     */
    private String filterString;

    /**
     * Position/order of the swimlane on the board (for display ordering).
     */
    private Integer position;
}
