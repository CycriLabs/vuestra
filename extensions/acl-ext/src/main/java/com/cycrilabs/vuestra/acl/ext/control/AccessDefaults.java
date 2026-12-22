package com.cycrilabs.vuestra.acl.ext.control;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.context.OrganizationMembership;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Ownership and entries of newly created entities.
 */
public final class AccessDefaults {
    private AccessDefaults() {
    }

    /**
     * The owner of a new entity: the current person, or one of the active organizations the
     * person is employed by.
     *
     * @param context
     *         who creates the entity
     * @param organizationId
     *         the organization that should own the entity; {@code null} for the current person
     * @throws DataNotFoundException
     *         if the person is not employed by the organization
     * @throws AccessDeniedException
     *         if no person is connected to the login, or the organization is archived
     */
    public static Principal owner(final AccessContext context, final UUID organizationId)
            throws DataNotFoundException {
        if (organizationId == null) {
            return Principal.person(context.requirePersonId());
        }
        return Principal.organization(
                requireActiveOrganization(context, organizationId).organizationId());
    }

    /**
     * The entries of a new entity: none for an entity owned by a person; for an entity owned by an
     * organization an entry for the organization with the module's default permission and a
     * {@link Permission#MANAGE} entry for the creator.
     *
     * @param owner
     *         the owner from {@link #owner(AccessContext, UUID)}
     * @param context
     *         who creates the entity
     * @param organizationPermission
     *         the permission of the owner organization's employees, e.g. {@link Permission#WRITE}
     */
    public static List<Grant> entries(final Principal owner, final AccessContext context,
            final Permission organizationPermission) {
        return switch (owner.type()) {
            case PERSON -> List.of();
            case ORGANIZATION -> List.of(new Grant(owner, organizationPermission),
                    new Grant(Principal.person(context.requirePersonId()), Permission.MANAGE));
        };
    }

    /**
     * The active employment of the person by the organization, which has to be active as well.
     */
    static OrganizationMembership requireActiveOrganization(final AccessContext context,
            final UUID organizationId) throws DataNotFoundException {
        final OrganizationMembership membership = context.organization(organizationId)
                .orElseThrow(() -> new DataNotFoundException(MessageFormat.format(
                        "Organization \"{0}\" not found.", organizationId)));
        if (!membership.active()) {
            throw new AccessDeniedException(MessageFormat.format(
                    "Organization \"{0}\" is archived.", organizationId));
        }
        return membership;
    }
}
