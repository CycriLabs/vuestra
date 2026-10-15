package com.cycrilabs.vuestra.projects.api.kanban.entity;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO representing the issues shown on a Kanban board, grouped by swimlane and workflow state.
 */
@Getter
@Setter
public class KanbanBoardIssuesDTO {
    /**
     * The swimlanes of the board in position order, followed by the default swimlane holding the
     * issues that match no swimlane filter. An issue appears in the first matching swimlane only.
     */
    private List<KanbanBoardSwimlaneIssuesDTO> swimlanes;
}
