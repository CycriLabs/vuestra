package com.cycrilabs.vuestra.projects.core.workflows.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowStateCategory;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;

/**
 * Represents a state within a workflow.
 * Each state has a unique name within its workflow and optional metadata for UI rendering.
 * The position field allows ordering states for display in Kanban boards or sprint views, the
 * category tells whether issues in the state are to do, in progress or done.
 */
@Getter
@Setter
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_workflow_state_name",
                columnNames = { WorkflowState.COLUMN_WORKFLOW_ID, WorkflowState.COLUMN_NAME })
})
public class WorkflowState extends BaseEntity {
    public static final String COLUMN_WORKFLOW_ID = "workflow_id";
    public static final String COLUMN_NAME = "name";

    @NotBlank
    private String name;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String description;
    @Column(length = 50)
    private String color;
    private Integer position;
    /**
     * Whether issues in this state are to do, in progress or done.
     */
    @NotNull
    private WorkflowStateCategory category = WorkflowStateCategory.TODO;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_WORKFLOW_ID, foreignKey = @ForeignKey(name = "fk_workflow"))
    private Workflow workflow;
    @OneToMany(mappedBy = "workflowState", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Issue> issues = new ArrayList<>();

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WorkflowState)) {
            return false;
        }
        return getId() != null && getId().equals(((WorkflowState) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
