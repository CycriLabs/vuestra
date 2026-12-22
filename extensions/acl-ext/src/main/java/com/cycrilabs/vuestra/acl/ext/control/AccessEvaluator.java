package com.cycrilabs.vuestra.acl.ext.control;

import java.util.Collection;
import java.util.Optional;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.context.OrganizationMembership;
import com.cycrilabs.vuestra.acl.ext.entity.AccessControlled;
import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;

/**
 * Computes the effective permission of the current user on one entity; the highest of these
 * wins:
 * <ul>
 *     <li>the owner person: {@link Permission#MANAGE}</li>
 *     <li>owners and admins of the owner organization: {@link Permission#MANAGE}</li>
 *     <li>an entry for the person or one of the organizations the person is employed by: its
 *     permission</li>
 *     <li>visibility {@link Visibility#AUTHENTICATED}: {@link Permission#READ}</li>
 * </ul>
 * Access through an inactive organization is limited to {@link Permission#READ}.
 * {@link AccessContext#system()} gets {@link Permission#MANAGE}.
 */
public final class AccessEvaluator {
    private AccessEvaluator() {
    }

    /**
     * The effective permission on the entity; empty if the user may not even read it.
     */
    public static Optional<Permission> effective(final AccessControlled entity,
            final Collection<? extends AclEntryBase> entries, final AccessContext context) {
        final Ownership ownership = entity.getOwnership();
        return effective(ownership == null ? null : ownership.owner(), entity.getVisibility(),
                entries.stream().map(AclEntryBase::grant).toList(), context);
    }

    /**
     * The effective permission on an entity with the given owner ({@code null} if it has none),
     * visibility and entries; empty if the user may not even read it.
     */
    public static Optional<Permission> effective(final Principal owner,
            final Visibility visibility, final Collection<Grant> grants,
            final AccessContext context) {
        if (context.isSystem()) {
            return Optional.of(Permission.MANAGE);
        }
        Permission effective = visibility == Visibility.AUTHENTICATED ? Permission.READ : null;
        effective = Permission.highest(effective, ofOwner(owner, context));
        for (final Grant grant : grants) {
            effective = Permission.highest(effective, ofGrant(grant, context));
        }
        return Optional.ofNullable(effective);
    }

    private static Permission ofOwner(final Principal owner, final AccessContext context) {
        if (owner == null) {
            return null;
        }
        return switch (owner.type()) {
            case PERSON -> isCurrentPerson(owner, context) ? Permission.MANAGE : null;
            case ORGANIZATION -> context.organization(owner.id())
                    .filter(OrganizationMembership::admin)
                    .map(membership -> limit(membership, Permission.MANAGE))
                    .orElse(null);
        };
    }

    private static Permission ofGrant(final Grant grant, final AccessContext context) {
        final Principal principal = grant.principal();
        return switch (principal.type()) {
            case PERSON -> isCurrentPerson(principal, context) ? grant.permission() : null;
            case ORGANIZATION -> context.organization(principal.id())
                    .map(membership -> limit(membership, grant.permission()))
                    .orElse(null);
        };
    }

    private static boolean isCurrentPerson(final Principal principal,
            final AccessContext context) {
        return context.personId().filter(principal.id()::equals).isPresent();
    }

    private static Permission limit(final OrganizationMembership membership,
            final Permission permission) {
        return membership.active() ? permission : Permission.READ;
    }
}
