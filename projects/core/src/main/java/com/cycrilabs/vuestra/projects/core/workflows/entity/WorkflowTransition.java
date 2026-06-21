package com.cycrilabs.vuestra.projects.core.workflows.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Represents a directional transition between two states within a workflow.
 * Transitions define allowed state changes and include metadata for UI rendering.
 * The unique constraint allows multiple transitions between the same states with different names,
 * supporting different types of transitions (e.g., "Approve", "Fast-track Approve") that may have
 * different semantics or permissions.
 */
@Getter
@Setter
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_workflow_transition",
                columnNames = { WorkflowTransition.COLUMN_WORKFLOW_ID,
                        WorkflowTransition.COLUMN_FROM_STATE_ID,
                        WorkflowTransition.COLUMN_TO_STATE_ID })
})
public class WorkflowTransition extends BaseEntity {
    public static final String COLUMN_WORKFLOW_ID = "workflow_id";
    public static final String COLUMN_FROM_STATE_ID = "from_state_id";
    public static final String COLUMN_TO_STATE_ID = "to_state_id";

    @NotBlank
    @Column(length = 255)
    private String name;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String description;
    @Column(length = 50)
    private String color;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_WORKFLOW_ID, foreignKey = @ForeignKey(name = "fk_workflow"))
    private Workflow workflow;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_FROM_STATE_ID,
            foreignKey = @ForeignKey(name = "fk_from_state"))
    private WorkflowState fromState;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_TO_STATE_ID, foreignKey = @ForeignKey(name = "fk_to_state"))
    private WorkflowState toState;

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WorkflowTransition)) {
            return false;
        }
        return getId() != null && getId().equals(((WorkflowTransition) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
