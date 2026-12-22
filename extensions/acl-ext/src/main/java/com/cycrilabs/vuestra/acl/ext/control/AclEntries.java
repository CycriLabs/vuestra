package com.cycrilabs.vuestra.acl.ext.control;

import java.text.MessageFormat;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Changes of the access control list of an entity. Entries of principals that stay are changed in
 * place, as Hibernate inserts new rows before it deletes old ones, which would violate the unique
 * constraint on entity and principal.
 */
public final class AclEntries {
    private AclEntries() {
    }

    /**
     * Replace the entries with the requested ones. Nothing is changed if a check fails.
     *
     * @param entries
     *         the managed entries of the entity
     * @param requested
     *         the complete new list
     * @param context
     *         who changes the entries
     * @param add
     *         adds an entry for the grant to the entity
     * @throws InvalidAccessException
     *         if a principal is contained twice
     * @throws DataNotFoundException
     *         if an organization is added that the person is not employed by
     * @throws AccessDeniedException
     *         if an archived organization is added
     */
    public static void replace(final Collection<? extends AclEntryBase> entries,
            final Collection<Grant> requested, final AccessContext context,
            final Consumer<Grant> add) throws DataNotFoundException {
        final Map<Principal, Permission> remaining = new HashMap<>();
        for (final Grant grant : requested) {
            if (remaining.put(grant.principal(), grant.permission()) != null) {
                throw new InvalidAccessException(MessageFormat.format(
                        "The {0} \"{1}\" is contained more than once.",
                        grant.principal().type() == PrincipalType.PERSON ? "person"
                                                                        : "organization",
                        grant.principal().id()));
            }
        }
        for (final Principal principal : remaining.keySet()) {
            if (principal.type() == PrincipalType.ORGANIZATION
                    && entries.stream().noneMatch(e -> e.principal().equals(principal))) {
                AccessDefaults.requireActiveOrganization(context, principal.id());
            }
        }

        entries.removeIf(entry -> !remaining.containsKey(entry.principal()));
        entries.forEach(entry -> entry.setPermission(remaining.remove(entry.principal())));
        remaining.forEach((principal, permission) -> add.accept(
                new Grant(principal, permission)));
    }

    /**
     * Grant a permission to a principal, replacing the permission of an entry it already has.
     *
     * @param entries
     *         the managed entries of the entity
     * @param grant
     *         the principal and its new permission
     * @param add
     *         adds an entry for the grant to the entity
     */
    public static void put(final Collection<? extends AclEntryBase> entries, final Grant grant,
            final Consumer<Grant> add) {
        entries.stream()
                .filter(entry -> entry.principal().equals(grant.principal()))
                .findFirst()
                .ifPresentOrElse(entry -> entry.setPermission(grant.permission()),
                        () -> add.accept(grant));
    }
}
