package com.cycrilabs.vuestra.projects.api.kanban.entity;

import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO representing the issues of one swimlane of a Kanban board, grouped by workflow state.
 */
@Getter
@Setter
public class KanbanBoardSwimlaneIssuesDTO {
    /**
     * Unique identifier of the swimlane, {@code null} for the default swimlane holding the issues
     * that match no swimlane filter.
     */
    private UUID swimlaneId;

    /**
     * Name of the swimlane, {@code null} for the default swimlane.
     */
    private String name;

    /**
     * The visible workflow states of the board in workflow order, each with the issues of the
     * swimlane in that state.
     */
    private List<KanbanBoardStateIssuesDTO> states;
}
