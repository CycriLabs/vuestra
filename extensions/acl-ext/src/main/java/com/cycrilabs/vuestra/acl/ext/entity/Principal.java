package com.cycrilabs.vuestra.acl.ext.entity;

import java.util.Objects;
import java.util.UUID;

/**
 * A person or an organization that owns an entity or is granted access to it.
 *
 * @param type
 *         type of the principal
 * @param id
 *         id of the person or organization
 */
public record Principal(PrincipalType type, UUID id) {
    public Principal {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(id, "id");
    }

    public static Principal person(final UUID id) {
        return new Principal(PrincipalType.PERSON, id);
    }

    public static Principal organization(final UUID id) {
        return new Principal(PrincipalType.ORGANIZATION, id);
    }
}
