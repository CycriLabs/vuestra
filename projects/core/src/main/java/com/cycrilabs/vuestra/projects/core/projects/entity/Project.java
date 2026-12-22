package com.cycrilabs.vuestra.projects.core.projects.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.envers.Audited;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.acl.ext.entity.AccessControlled;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.projects.api.projects.entity.CreateProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectState;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectType;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.milestones.entity.Milestone;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.utility.strings.Slugifier;

/**
 * A project; of its attributes only owner and visibility are audited.
 */
@Getter
@Setter
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_slug", columnNames = { Project.COLUMN_SLUG })
})
@NamedQuery(name = Project.FIND_BY_SLUG,
        query = "SELECT p FROM Project p WHERE p.slug = :" + Project.COLUMN_SLUG)
public class Project extends BaseEntity implements AccessControlled {
    public static final String FIND_BY_SLUG = "Project.findBySlug";

    public static final String COLUMN_SLUG = "slug";
    public static final String COLUMN_WORKFLOW_ID = "workflow_id";

    @Column(length = CreateProjectDTO.MAX_ID_LENGTH)
    private String issuePatternId;
    @NotBlank
    private String title;
    @NotBlank
    private String slug;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String description;
    @NotNull
    private ProjectState state;
    @NotNull
    private ProjectType type;
    private String manager;
    private LocalDateTime startDate;
    private LocalDateTime dueDate;
    private boolean deleted;
    /**
     * Whether the project is planned in sprints (Scrum).
     */
    private boolean scrumEnabled;
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Issue> issues = new ArrayList<>();
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Milestone> milestones = new ArrayList<>();
    @Column(name = COLUMN_WORKFLOW_ID, insertable = false, updatable = false)
    private UUID workflowId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_WORKFLOW_ID, foreignKey = @ForeignKey(name = "fk_workflow_id"))
    private Workflow workflow;
    /**
     * Owner of the project; empty for projects created before ownership existed.
     */
    @Audited
    @Embedded
    private Ownership ownership;
    @Audited
    @NotNull
    @Enumerated(EnumType.STRING)
    private Visibility visibility;
    @BatchSize(size = 50)
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProjectAclEntry> aclEntries = new ArrayList<>();

    @Override
    protected void prePersist() {
        super.prePersist();
        slug = Slugifier.slugify(title);
    }

    public void addIssue(final Issue issue) {
        issues.add(issue);
        issue.setProject(this);
    }

    /**
     * Add an ACL entry with the principal and permission of the grant.
     */
    public void addAclEntry(final Grant grant) {
        final ProjectAclEntry entry = new ProjectAclEntry();
        entry.apply(grant);
        entry.setProject(this);
        aclEntries.add(entry);
    }

    public void addMilestone(final Milestone milestone) {
        milestones.add(milestone);
        milestone.setProject(this);
    }
}
