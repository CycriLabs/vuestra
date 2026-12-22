package com.cycrilabs.vuestra.acl.ext.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * An entry of an access control list: grants a permission on one entity to a person or an
 * organization. Each module extends it with a relation to its entity and a table that is unique
 * per entity and principal, e.g. {@code project_acl (project_id, principal_type, principal_id)}.
 * There is no foreign key into the persons module; entries of persons or organizations that no
 * longer exist never match.
 */
@Getter
@Setter
@MappedSuperclass
public abstract class AclEntryBase extends BaseEntity {
    /**
     * Attribute name of {@link #principalType}, e.g. for Criteria queries.
     */
    public static final String PRINCIPAL_TYPE = "principalType";
    /**
     * Attribute name of {@link #principalId}, e.g. for Criteria queries.
     */
    public static final String PRINCIPAL_ID = "principalId";
    /**
     * Attribute name of {@link #permission}, e.g. for Criteria queries.
     */
    public static final String PERMISSION = "permission";

    @Enumerated(EnumType.STRING)
    @Column(name = "principal_type", nullable = false)
    private PrincipalType principalType;
    @Column(name = "principal_id", nullable = false)
    private UUID principalId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Permission permission;

    /**
     * The principal of the entry.
     */
    public Principal principal() {
        return new Principal(principalType, principalId);
    }

    /**
     * The principal and permission of the entry.
     */
    public Grant grant() {
        return new Grant(principal(), permission);
    }

    /**
     * Set principal and permission from the grant.
     */
    public void apply(final Grant grant) {
        principalType = grant.principal().type();
        principalId = grant.principal().id();
        permission = grant.permission();
    }
}
