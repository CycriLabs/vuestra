package com.cycrilabs.vuestra.projects.api.kanban.entity;

import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;

/**
 * DTO representing the issues of one swimlane of a Kanban board in one workflow state, i.e. one
 * cell of the board.
 */
@Getter
@Setter
public class KanbanBoardStateIssuesDTO {
    /**
     * Reference to the workflow state of the board column.
     */
    private UUID workflowStateId;

    /**
     * The issues of the swimlane in the workflow state.
     */
    private List<IssueDTO> issues;
}
