package com.cycrilabs.vuestra.projects.core.kanban.entity;

import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;

/**
 * Represents the settings of a Kanban board column, i.e. of a state of the workflow of the board's
 * project. The WIP limit is informational only, moves exceeding it are not rejected.
 */
@Getter
@Setter
@Embeddable
public class KanbanBoardColumnSetting {
    public static final String COLUMN_WORKFLOW_STATE_ID = "workflow_state_id";

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_WORKFLOW_STATE_ID,
            foreignKey = @ForeignKey(name = "fk_workflow_state"))
    private WorkflowState state;
    @Positive
    private Integer wipLimit;
}
