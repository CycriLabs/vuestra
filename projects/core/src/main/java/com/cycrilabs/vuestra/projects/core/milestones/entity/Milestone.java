package com.cycrilabs.vuestra.projects.core.milestones.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.hibernate.envers.RelationTargetAuditMode;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;

@Getter
@Setter
@Entity
@Audited
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "cuk_project_version",
                columnNames = { Milestone.COLUMN_VERSION, Milestone.COLUMN_PROJECT_ID })
})
@NamedQuery(name = Milestone.FIND_EXISTING_VERSION,
        query = "SELECT m FROM Milestone m WHERE m.version = :" + Milestone.COLUMN_VERSION +
                " AND m.project.id = :" + Milestone.COLUMN_PROJECT_ID)
public class Milestone extends BaseEntity {
    public static final String FIND_EXISTING_VERSION = "Milestone.findExistingVersion";

    public static final String COLUMN_PROJECT_ID = "project_id";
    public static final String COLUMN_VERSION = "version";

    @NotBlank
    private String version;
    private String description;
    private LocalDate startDate;
    private LocalDate dueDate;
    private boolean deleted;
    private boolean closed;
    @NotAudited
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_PROJECT_ID, foreignKey = @ForeignKey(name = "fk_project"))
    private Project project;
    @NotAudited
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @OneToMany(mappedBy = "milestone", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Issue> issues = new ArrayList<>();
}

