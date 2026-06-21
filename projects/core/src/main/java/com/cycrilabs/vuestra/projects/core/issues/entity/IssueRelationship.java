package com.cycrilabs.vuestra.projects.core.issues.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipType;

@Getter
@Setter
@Entity
@Table(name = "issue_relationship", uniqueConstraints = {
        @UniqueConstraint(name = "uk_source_target_type",
                columnNames = { "source_issue_id", "target_issue_id", "type" })
})
public class IssueRelationship extends BaseEntity {
    public static final String COLUMN_SOURCE_ISSUE_ID = "source_issue_id";
    public static final String COLUMN_TARGET_ISSUE_ID = "target_issue_id";

    @Enumerated(EnumType.STRING)
    @NotNull
    private IssueRelationshipType type;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_SOURCE_ISSUE_ID, foreignKey = @ForeignKey(name = "fk_source_issue"))
    private Issue sourceIssue;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_TARGET_ISSUE_ID, foreignKey = @ForeignKey(name = "fk_target_issue"))
    private Issue targetIssue;

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof IssueRelationship)) {
            return false;
        }
        return getId() != null && getId().equals(((IssueRelationship) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
