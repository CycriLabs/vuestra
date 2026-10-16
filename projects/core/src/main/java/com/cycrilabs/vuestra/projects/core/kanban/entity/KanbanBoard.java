package com.cycrilabs.vuestra.projects.core.kanban.entity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.validation.Valid;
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
 * project's workflow, optionally limited to the visible states, and may have settings such as a
 * WIP limit. The board has no workflow of its own, it always follows the workflow of its project.
 * The optional filter string limits which of the project's issues are shown on the board at all,
 * swimlanes then group these issues by their filter string. Both filter strings follow the syntax
 * described by {@link com.cycrilabs.vuestra.projects.core.kanban.control.SwimlaneFilter}.
 */
@Getter
@Setter
@Entity
public class KanbanBoard extends BaseEntity {
    public static final String COLUMN_PROJECT_ID = "project_id";
    public static final String COLUMN_KANBAN_BOARD_ID = "kanban_board_id";
    public static final String COLUMN_WORKFLOW_STATE_ID = "workflow_state_id";
    public static final String TABLE_VISIBLE_STATE = "kanban_board_visible_state";
    public static final String TABLE_COLUMN_SETTING = "kanban_board_column_setting";

    @NotBlank
    private String name;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String description;
    /**
     * Filter string limiting the issues shown on the board. If {@code null}, all issues of the
     * project are shown.
     */
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String filterString;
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
    /**
     * Settings of the columns, at most one per workflow state. Columns without settings have no
     * WIP limit.
     */
    @ElementCollection
    @CollectionTable(name = TABLE_COLUMN_SETTING,
            joinColumns = @JoinColumn(name = COLUMN_KANBAN_BOARD_ID,
                    foreignKey = @ForeignKey(name = "fk_kanban_board")))
    private List<@Valid KanbanBoardColumnSetting> columnSettings = new ArrayList<>();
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
     * Replace the column settings of the board.
     *
     * @param settings the column settings, {@code null} or empty to remove all column settings
     */
    public void replaceColumnSettings(final List<KanbanBoardColumnSetting> settings) {
        columnSettings.clear();
        if (settings != null) {
            columnSettings.addAll(settings);
        }
    }

    /**
     * Remove all references to workflow states from the board, e.g. before the states of its
     * workflow are replaced.
     */
    public void clearStates() {
        replaceVisibleStates(null);
        replaceColumnSettings(null);
    }

    /**
     * Move the visible states and column settings into the given workflow: each state is replaced
     * by the state with the same name, states without such a state in the workflow are dropped.
     *
     * @param workflow the workflow of the board's project
     */
    public void migrateStates(final Workflow workflow) {
        migrateStates(workflow, stateNames());
    }

    /**
     * Replace the visible states and column settings by the states of the given workflow with the
     * given names, names without such a state in the workflow are dropped.
     *
     * @param workflow   the workflow of the board's project
     * @param stateNames the names of the states referenced by the board
     */
    public void migrateStates(final Workflow workflow, final StateNames stateNames) {
        replaceVisibleStates(stateNames.visibleStates()
                .stream()
                .map(workflow::findStateByName)
                .filter(Objects::nonNull)
                .toList());
        final List<KanbanBoardColumnSetting> settings = new ArrayList<>();
        stateNames.wipLimits().forEach((stateName, wipLimit) -> {
            final WorkflowState state = workflow.findStateByName(stateName);
            if (state != null) {
                final KanbanBoardColumnSetting setting = new KanbanBoardColumnSetting();
                setting.setState(state);
                setting.setWipLimit(wipLimit);
                settings.add(setting);
            }
        });
        replaceColumnSettings(settings);
    }

    /**
     * Collect the names of the states referenced by the board.
     */
    public StateNames stateNames() {
        final Map<String, Integer> wipLimits = new LinkedHashMap<>();
        columnSettings.forEach(
                setting -> wipLimits.put(setting.getState().getName(), setting.getWipLimit()));
        return new StateNames(visibleStates.stream()
                .map(WorkflowState::getName)
                .toList(), wipLimits);
    }

    /**
     * The workflow states referenced by a board, by state name.
     *
     * @param visibleStates the names of the visible states
     * @param wipLimits     the WIP limits of the column settings by state name, a value is
     *                      {@code null} if the column has no limit
     */
    public record StateNames(List<String> visibleStates, Map<String, Integer> wipLimits) {
    }
}
