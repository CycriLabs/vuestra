package com.cycrilabs.vuestra.projects.core.issues.entity;

import static com.cycrilabs.vuestra.projects.api.issues.entity.Constants.MAX_IDENTIFIER_LENGTH;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.hibernate.envers.RelationTargetAuditMode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuePriority;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueType;
import com.cycrilabs.vuestra.projects.core.milestones.entity.Milestone;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.sprints.entity.Sprint;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;

@Getter
@Setter
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "cuk_project_businessId",
                columnNames = { Issue.COLUMN_BUSINESS_ID, Issue.COLUMN_PROJECT_ID })
})
@NamedQuery(name = Issue.FIND_BY_PROJECT_AND_BUSINESS_ID,
        query = "SELECT i FROM Issue i WHERE i.project.id = :" + Issue.COLUMN_PROJECT_ID
                + " AND i.businessId = :" + Issue.COLUMN_BUSINESS_ID + " AND i.deleted = :"
                + Issue.COLUMN_DELETED)
@Audited
public class Issue extends BaseEntity {
    public static final String FIND_BY_PROJECT_AND_BUSINESS_ID =
            "Issue.findByProjectIdAndBusinessId";

    public static final String COLUMN_PROJECT_ID = "project_id";
    public static final String COLUMN_MILESTONE_ID = "milestone_id";
    public static final String COLUMN_PARENT_ID = "parent_id";
    public static final String COLUMN_WORKFLOW_STATE_ID = "workflow_state_id";
    public static final String COLUMN_SPRINT_ID = "sprint_id";
    public static final String COLUMN_BUSINESS_ID = "businessId";
    public static final String COLUMN_DELETED = "deleted";

    @NotBlank
    private String title;
    @NotBlank
    @Column(length = MAX_IDENTIFIER_LENGTH)
    private String businessId;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String description;
    @NotNull
    private IssueType type;
    @NotNull
    private IssuePriority priority;
    private LocalDateTime startDate;
    private LocalDateTime dueDate;
    /**
     * Estimation in minutes for working on the issue.
     */
    @PositiveOrZero
    private Long estimation;
    private String assignee;
    private boolean deleted;
    /**
     * Position of the issue among the issues of its project, e.g. in the backlog; see
     * {@link com.cycrilabs.vuestra.projects.core.issues.control.IssueRanks}.
     */
    @NotBlank
    @NotAudited
    private String rank;
    @NotAudited
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_PROJECT_ID, foreignKey = @ForeignKey(name = "fk_project"))
    private Project project;
    @NotAudited
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_MILESTONE_ID, foreignKey = @ForeignKey(name = "fk_milestone"))
    private Milestone milestone;
    @NotAudited
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_PARENT_ID, foreignKey = @ForeignKey(name = "fk_parent_issue"))
    private Issue parent;
    /**
     * Owns the {@value #COLUMN_WORKFLOW_STATE_ID} column, so that Envers audits state changes by
     * ID. Envers ignores changes of non-updatable properties, hence the relation is the read-only
     * side.
     */
    @Column(name = COLUMN_WORKFLOW_STATE_ID)
    private UUID workflowStateId;
    @NotAudited
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = COLUMN_WORKFLOW_STATE_ID, insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_workflow_state"))
    private WorkflowState workflowState;

    /**
     * Owns the {@value #COLUMN_SPRINT_ID} column, so that Envers audits sprint changes by ID, see
     * {@link #workflowStateId}. Issues without sprint are in the backlog.
     */
    @Column(name = COLUMN_SPRINT_ID)
    private UUID sprintId;
    @NotAudited
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_SPRINT_ID, insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_sprint"))
    private Sprint sprint;

    /**
     * Sets the workflow state together with {@link #workflowStateId}, which is the persisted and
     * audited side of the association.
     */
    public void setWorkflowState(final WorkflowState workflowState) {
        this.workflowState = workflowState;
        this.workflowStateId = workflowState != null ? workflowState.getId() : null;
    }

    /**
     * Sets the sprint together with {@link #sprintId}, which is the persisted and audited side of
     * the association.
     *
     * @param sprint the sprint, {@code null} to move the issue into the backlog
     */
    public void setSprint(final Sprint sprint) {
        this.sprint = sprint;
        this.sprintId = sprint != null ? sprint.getId() : null;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Issue)) {
            return false;
        }
        return getId() != null && getId().equals(((Issue) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
