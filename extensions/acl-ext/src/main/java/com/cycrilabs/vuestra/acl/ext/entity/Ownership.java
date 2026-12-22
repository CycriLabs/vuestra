package com.cycrilabs.vuestra.acl.ext.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Owner of an access controlled entity: a person or an organization. Stored in the columns
 * {@code owner_type} and {@code owner_id}, without a foreign key into the persons module. Both
 * columns are empty for entities without owner, e.g. ones created before ownership existed.
 */
@Getter
@Setter
@NoArgsConstructor
@Embeddable
public class Ownership {
    /**
     * Attribute name of {@link #ownerType}, e.g. for Criteria queries.
     */
    public static final String OWNER_TYPE = "ownerType";
    /**
     * Attribute name of {@link #ownerId}, e.g. for Criteria queries.
     */
    public static final String OWNER_ID = "ownerId";

    @Enumerated(EnumType.STRING)
    @Column(name = "owner_type")
    private PrincipalType ownerType;
    @Column(name = "owner_id")
    private UUID ownerId;

    public Ownership(final Principal owner) {
        ownerType = owner.type();
        ownerId = owner.id();
    }

    /**
     * The owner as principal; {@code null} if the entity has no owner.
     */
    public Principal owner() {
        return ownerType == null || ownerId == null ? null : new Principal(ownerType, ownerId);
    }
}
