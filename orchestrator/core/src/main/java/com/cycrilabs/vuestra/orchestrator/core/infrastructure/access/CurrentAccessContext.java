package com.cycrilabs.vuestra.orchestrator.core.infrastructure.access;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.context.OrganizationMembership;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.OrganizationsService;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationRole;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonStatus;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

/**
 * The {@link AccessContext} of the current request: the person connected to the login and the
 * organizations the person is actively employed by. Built on first use and kept for the request.
 */
@RequiredArgsConstructor
@RequestScoped
public class CurrentAccessContext {
    private static final Set<OrganizationRole> ADMIN_ROLES =
            EnumSet.of(OrganizationRole.OWNER, OrganizationRole.ADMIN);

    private final AuthenticatedUser authenticatedUser;
    private final OrganizationsService organizationsService;

    private AccessContext context;

    /**
     * The access context of the current request.
     */
    public AccessContext get() {
        if (context == null) {
            final UUID personId = personId(authenticatedUser.getPersonId());
            context = personId == null
                      ? of(null, List.of())
                      : of(personId, organizationsService.readMine(null).getData());
        }
        return context;
    }

    /**
     * The access context of the person with the given active employments.
     */
    static AccessContext of(final UUID personId, final Collection<OrganizationDTO> organizations) {
        return AccessContext.of(personId, organizations.stream()
                .map(organization -> new OrganizationMembership(organization.getId(),
                        ADMIN_ROLES.contains(organization.getMyRole()),
                        organization.getStatus() == PersonStatus.ACTIVE))
                .toList());
    }

    private static UUID personId(final String personId) {
        if (personId == null || personId.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(personId);
        } catch (final IllegalArgumentException e) {
            return null;
        }
    }
}
