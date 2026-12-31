package com.cycrilabs.vuestra.acl.ext.control;

import java.util.Optional;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Transfer of the ownership of an entity. Who keeps access depends on the previous owner:
 * <ul>
 *     <li>A person as the previous owner keeps {@link Permission#MANAGE}.</li>
 *     <li>An organization as the previous owner gets no entry, as an entry applies to all its
 *     employees, while only its owners and admins manage what it owns. Instead, the person who
 *     transfers the ownership keeps {@link Permission#MANAGE}.</li>
 * </ul>
 * Entries that exist already stay, also one of the previous owner organization.
 */
public final class OwnershipTransfer {
    private OwnershipTransfer() {
    }

    /**
     * Check a transfer of the ownership and return the entry to add for it.
     *
     * @param owner
     *         the current owner; {@code null} if the entity has none
     * @param effective
     *         the effective permission of the user on the entity, which has to be
     *         {@link Permission#MANAGE}
     * @param target
     *         the new owner: the current person, one of the active organizations the person is
     *         employed by, or another person, whose existence the caller checks
     * @param context
     *         who transfers the ownership
     * @return the {@link Permission#MANAGE} entry for the previous owner person, or for the current
     *         person if an organization was the owner; it replaces any entry the person already
     *         has. Empty if nobody needs one: the owner does not change, there was none, the
     *         current person is the new owner, or the context has no person
     * @throws DataNotFoundException
     *         if the target is an organization the person is not employed by
     * @throws AccessDeniedException
     *         if the user lacks {@link Permission#MANAGE}, or the target organization is archived
     */
    public static Optional<Grant> transfer(final Principal owner, final Permission effective,
            final Principal target, final AccessContext context) throws DataNotFoundException {
        if (!effective.includes(Permission.MANAGE)) {
            throw new AccessDeniedException(
                    "Transferring the ownership requires the permission MANAGE.");
        }
        switch (target.type()) {
            case PERSON -> {
                // any person; the caller checks that it exists
            }
            case ORGANIZATION -> AccessDefaults.requireActiveOrganization(context, target.id());
        }
        if (owner == null || target.equals(owner)) {
            return Optional.empty();
        }
        final Optional<Principal> keeper = switch (owner.type()) {
            case PERSON -> Optional.of(owner);
            case ORGANIZATION -> context.personId()
                    .map(Principal::person)
                    .filter(person -> !person.equals(target));
        };
        return keeper.map(person -> new Grant(person, Permission.MANAGE));
    }
}
