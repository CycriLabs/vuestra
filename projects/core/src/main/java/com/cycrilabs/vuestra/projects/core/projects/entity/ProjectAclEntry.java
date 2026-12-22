package com.cycrilabs.vuestra.projects.core.projects.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.envers.AuditOverride;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;

/**
 * An entry of the access control list of a project. Issues and the other parts of a project have
 * no entries of their own; they are accessible as far as their project is.
 */
@Getter
@Setter
@Entity
@Audited
@AuditOverride(forClass = AclEntryBase.class)
@Table(name = "project_acl", uniqueConstraints = @UniqueConstraint(
        name = "uk_project_acl_principal",
        columnNames = { "project_id", "principal_type", "principal_id" }))
public class ProjectAclEntry extends AclEntryBase {
    /**
     * Attribute name of {@link #project}, e.g. for Criteria queries.
     */
    public static final String PROJECT = "project";

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", foreignKey = @ForeignKey(name = "fk_project_acl_project"))
    private Project project;
}
