package com.cycrilabs.vuestra.projects.core.kanban.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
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

/**
 * Represents a Kanban board of a project. The columns of the board are the states of the
 * project's workflow, optionally limited to the visible states. Swimlanes group the issues on the
 * board by their filter string.
 */
@Getter
@Setter
@Entity
public class KanbanBoard extends BaseEntity {
    public static final String COLUMN_PROJECT_ID = "project_id";
    public static final String COLUMN_WORKFLOW_ID = "workflow_id";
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
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_WORKFLOW_ID, foreignKey = @ForeignKey(name = "fk_workflow"))
    private Workflow workflow;
    /**
     * IDs of the workflow states shown as columns. If empty, all workflow states are shown.
     */
    @ElementCollection
    @CollectionTable(name = TABLE_VISIBLE_STATE,
            joinColumns = @JoinColumn(name = COLUMN_KANBAN_BOARD_ID,
                    foreignKey = @ForeignKey(name = "fk_kanban_board")))
    @Column(name = COLUMN_WORKFLOW_STATE_ID, nullable = false)
    private List<UUID> visibleStateIds = new ArrayList<>();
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
     * @param stateIds the IDs of the visible workflow states, {@code null} or empty to show all
     *                 workflow states
     */
    public void replaceVisibleStateIds(final List<UUID> stateIds) {
        visibleStateIds.clear();
        if (stateIds != null) {
            stateIds.stream()
                    .distinct()
                    .forEach(visibleStateIds::add);
        }
    }
}
