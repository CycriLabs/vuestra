package com.cycrilabs.vuestra.acl.ext.control;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Collectors;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.context.OrganizationMembership;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;

/**
 * The conditions an entity has to meet for the current user to hold at least a permission on it,
 * the same rules as {@link AccessEvaluator}, prepared for a database query: an entity matches if
 * one of the conditions holds. {@link AclPredicates} turns it into a Criteria predicate. The
 * organization ids are sorted, so that the same context always gives the same SQL.
 *
 * @param unrestricted
 *         every entity matches ({@link AccessContext#system()})
 * @param visibleToAuthenticated
 *         entities visible to all authenticated users match
 * @param personId
 *         entities owned by this person, or with an entry for it, match
 * @param ownerOrganizationIds
 *         entities owned by one of these organizations match
 * @param entryOrganizationIds
 *         entities with an entry for one of these organizations match
 * @param entryPermissions
 *         the permissions an entry needs to match
 */
public record AclFilter(boolean unrestricted, boolean visibleToAuthenticated,
        Optional<UUID> personId, Set<UUID> ownerOrganizationIds, Set<UUID> entryOrganizationIds,
        Set<Permission> entryPermissions) {
    /**
     * The filter for entities the context holds at least the required permission on.
     */
    public static AclFilter of(final AccessContext context, final Permission required) {
        if (context.isSystem()) {
            return new AclFilter(true, true, Optional.empty(), Set.of(), Set.of(),
                    required.andAbove());
        }
        final boolean read = required == Permission.READ;
        // access through inactive organizations is limited to READ
        final Set<OrganizationMembership> usable = context.organizations().stream()
                .filter(membership -> read || membership.active())
                .collect(Collectors.toSet());
        return new AclFilter(false, read, context.personId(),
                ids(usable.stream().filter(OrganizationMembership::admin)
                        .collect(Collectors.toSet())),
                ids(usable), required.andAbove());
    }

    /**
     * Whether no entity can match.
     */
    public boolean matchesNothing() {
        return !unrestricted && !visibleToAuthenticated && personId.isEmpty()
                && ownerOrganizationIds.isEmpty() && entryOrganizationIds.isEmpty();
    }

    private static Set<UUID> ids(final Set<OrganizationMembership> memberships) {
        final Set<UUID> ids = new TreeSet<>();
        memberships.forEach(membership -> ids.add(membership.organizationId()));
        return Collections.unmodifiableSet(ids);
    }
}
