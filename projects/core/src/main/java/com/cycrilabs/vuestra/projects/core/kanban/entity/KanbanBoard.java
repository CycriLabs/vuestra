package com.cycrilabs.vuestra.projects.core.kanban.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;

/**
 * Represents a Kanban board of a project. The columns of the board are the states of the
 * project's workflow, optionally limited to the visible states. The board has no workflow of its
 * own, it always follows the workflow of its project. Swimlanes group the issues on the
 * board by their filter string.
 */
@Getter
@Setter
@Entity
public class KanbanBoard extends BaseEntity {
    public static final String COLUMN_PROJECT_ID = "project_id";
    public static final String COLUMN_KANBAN_BOARD_ID = "kanban_board_id";
    public static final String COLUMN_WORKFLOW_STATE_ID = "workflow_state_id";
    public static final String TABLE_VISIBLE_STATE = "kanban_board_visible_state";

    @NotBlank
    private String name;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String description;
    private boolean deleted;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_PROJECT_ID, foreignKey = @ForeignKey(name = "fk_project"))
    private Project project;
    /**
     * Workflow states shown as columns. If empty, all workflow states are shown.
     */
    @ManyToMany
    @JoinTable(name = TABLE_VISIBLE_STATE,
            joinColumns = @JoinColumn(name = COLUMN_KANBAN_BOARD_ID,
                    foreignKey = @ForeignKey(name = "fk_kanban_board")),
            inverseJoinColumns = @JoinColumn(name = COLUMN_WORKFLOW_STATE_ID,
                    foreignKey = @ForeignKey(name = "fk_workflow_state")))
    private List<WorkflowState> visibleStates = new ArrayList<>();
    @OneToMany(mappedBy = "board", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    private List<KanbanBoardSwimlane> swimlanes = new ArrayList<>();

    public void addSwimlane(final KanbanBoardSwimlane swimlane) {
        swimlanes.add(swimlane);
        swimlane.setBoard(this);
    }

    /**
     * Replace the visible states of the board.
     *
     * @param states the visible workflow states, {@code null} or empty to show all workflow
     *               states
     */
    public void replaceVisibleStates(final List<WorkflowState> states) {
        visibleStates.clear();
        if (states != null) {
            states.stream()
                    .distinct()
                    .forEach(visibleStates::add);
        }
    }

    /**
     * Move the visible states into the given workflow: each visible state is replaced by the
     * state with the same name, states without such a state in the workflow are dropped.
     *
     * @param workflow the workflow of the board's project
     */
    public void migrateVisibleStates(final Workflow workflow) {
        migrateVisibleStates(workflow, visibleStateNames());
    }

    /**
     * Replace the visible states by the states of the given workflow with the given names, names
     * without such a state in the workflow are dropped.
     *
     * @param workflow   the workflow of the board's project
     * @param stateNames the names of the visible states
     */
    public void migrateVisibleStates(final Workflow workflow, final List<String> stateNames) {
        replaceVisibleStates(stateNames.stream()
                .map(workflow::findStateByName)
                .filter(Objects::nonNull)
                .toList());
    }

    public List<String> visibleStateNames() {
        return visibleStates.stream()
                .map(WorkflowState::getName)
                .toList();
    }
}
