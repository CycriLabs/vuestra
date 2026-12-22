package com.cycrilabs.vuestra.acl.ext.context;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;

/**
 * Who accesses access controlled entities: the current person and the organizations the person is
 * actively employed by. Passed explicitly to core services and repositories; the orchestrator
 * builds it once per request. Process tasks and batch jobs use {@link #system()}, which skips all
 * checks and filters.
 */
public final class AccessContext {
    private static final AccessContext SYSTEM = new AccessContext(true, null, Map.of());

    private final boolean system;
    private final UUID personId;
    private final Map<UUID, OrganizationMembership> organizations;

    private AccessContext(final boolean system, final UUID personId,
            final Map<UUID, OrganizationMembership> organizations) {
        this.system = system;
        this.personId = personId;
        this.organizations = organizations;
    }

    /**
     * The context of an authenticated user.
     *
     * @param personId
     *         the person connected to the login; {@code null} if there is none, then only
     *         entities visible to all authenticated users are accessible
     * @param organizations
     *         the active employments of the person
     */
    public static AccessContext of(final UUID personId,
            final Collection<OrganizationMembership> organizations) {
        return new AccessContext(false, personId, organizations.stream()
                .collect(Collectors.toUnmodifiableMap(OrganizationMembership::organizationId,
                        Function.identity())));
    }

    /**
     * The context of process tasks and batch jobs: every check passes, no filter applies.
     */
    public static AccessContext system() {
        return SYSTEM;
    }

    public boolean isSystem() {
        return system;
    }

    /**
     * The person connected to the login, if any; never present for {@link #system()}.
     */
    public Optional<UUID> personId() {
        return Optional.ofNullable(personId);
    }

    /**
     * The person connected to the login.
     *
     * @throws AccessDeniedException
     *         if no person is connected to the login, or for {@link #system()}
     */
    public UUID requirePersonId() {
        if (personId == null) {
            throw new AccessDeniedException("No person is connected to the login.");
        }
        return personId;
    }

    /**
     * The active employment of the person by the organization, if any.
     */
    public Optional<OrganizationMembership> organization(final UUID organizationId) {
        return Optional.ofNullable(organizations.get(organizationId));
    }

    /**
     * The active employments of the person.
     */
    public Collection<OrganizationMembership> organizations() {
        return organizations.values();
    }
}
