package com.cycrilabs.vuestra.acl.ext.control;

import java.text.MessageFormat;
import java.util.Collection;
import java.util.Optional;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.AccessControlled;
import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Requires a permission on an entity. Users that may not even read the entity get a
 * {@link DataNotFoundException}, so that its existence is not revealed; users that may read it but
 * lack the required permission get an {@link AccessDeniedException}.
 */
public final class AccessGuard {
    private AccessGuard() {
    }

    /**
     * Require the permission on the entity.
     *
     * @param entity
     *         the entity
     * @param entries
     *         the entity's ACL entries
     * @param context
     *         who accesses the entity
     * @param required
     *         the required permission
     * @param entityName
     *         name of the entity type for messages, e.g. {@code Project}
     * @param id
     *         id of the entity for messages
     * @return the effective permission
     * @throws DataNotFoundException
     *         if the user may not read the entity
     * @throws AccessDeniedException
     *         if the user may read the entity but lacks the required permission
     */
    public static Permission require(final AccessControlled entity,
            final Collection<? extends AclEntryBase> entries, final AccessContext context,
            final Permission required, final String entityName, final Object id)
            throws DataNotFoundException {
        return require(AccessEvaluator.effective(entity, entries, context), required, entityName,
                id);
    }

    /**
     * Require the permission, given the effective one.
     *
     * @param effective
     *         the effective permission, empty if the user may not read the entity
     * @return the effective permission
     * @see #require(AccessControlled, Collection, AccessContext, Permission, String, Object)
     */
    public static Permission require(final Optional<Permission> effective,
            final Permission required, final String entityName, final Object id)
            throws DataNotFoundException {
        final Permission permission = effective.orElseThrow(() -> new DataNotFoundException(
                MessageFormat.format("{0} \"{1}\" not found.", entityName, id)));
        if (!permission.includes(required)) {
            throw new AccessDeniedException(MessageFormat.format(
                    "{0} \"{1}\" requires the permission {2}; you have {3}.", entityName, id,
                    required, permission));
        }
        return permission;
    }
}
