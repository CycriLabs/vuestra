package com.cycrilabs.vuestra.acl.ext.context;

import java.util.Objects;
import java.util.UUID;

/**
 * An active employment of the current person by an organization, as far as access control needs
 * it.
 *
 * @param organizationId
 *         id of the organization
 * @param admin
 *         whether the person is an owner or admin of the organization
 * @param active
 *         whether the organization is active, i.e. not archived; access through an inactive
 *         organization is limited to {@link com.cycrilabs.vuestra.acl.ext.entity.Permission#READ}
 */
public record OrganizationMembership(UUID organizationId, boolean admin, boolean active) {
    public OrganizationMembership {
        Objects.requireNonNull(organizationId, "organizationId");
    }
}
