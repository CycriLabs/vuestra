package com.cycrilabs.vuestra.projects.core.sprints.entity;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintConstants;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintState;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;

/**
 * A sprint of a Scrum-enabled project: a time-boxed iteration with a goal. Sprints are planned,
 * then started (active) and finally completed; a project has at most one active sprint.
 */
@Getter
@Setter
@Entity
public class Sprint extends BaseEntity {
    public static final String COLUMN_PROJECT_ID = "project_id";

    @NotBlank
    @Column(length = SprintConstants.MAX_NAME_LENGTH)
    private String name;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String goal;
    private LocalDate startDate;
    private LocalDate endDate;
    @NotNull
    private SprintState state = SprintState.PLANNED;
    @Column(name = COLUMN_PROJECT_ID, insertable = false, updatable = false)
    private UUID projectId;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_PROJECT_ID, foreignKey = @ForeignKey(name = "fk_project"))
    private Project project;

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Sprint)) {
            return false;
        }
        return getId() != null && getId().equals(((Sprint) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
