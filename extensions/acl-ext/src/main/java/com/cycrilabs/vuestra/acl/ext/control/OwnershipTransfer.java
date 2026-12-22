package com.cycrilabs.vuestra.acl.ext.control;

import java.util.Optional;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Transfer of the ownership of an entity.
 */
public final class OwnershipTransfer {
    private OwnershipTransfer() {
    }

    /**
     * Check a transfer of the ownership and return the entry the previous owner keeps.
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
     * @return the {@link Permission#MANAGE} entry for the previous owner, which replaces any
     *         entry it already has; empty if the owner does not change or there was none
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
        return Optional.of(new Grant(owner, Permission.MANAGE));
    }
}
