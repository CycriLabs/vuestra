package com.cycrilabs.vuestra.acl.ext.control;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.criteria.CommonAbstractCriteria;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.AccessControlled;
import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;

/**
 * Criteria predicates that limit queries to the entities the current user holds a permission on;
 * the same rules as {@link AccessEvaluator}, see {@link AclFilter}:
 * <pre>
 * visibility = AUTHENTICATED (only for READ)
 * OR owner is the person OR owner is an organization the person administers
 * OR EXISTS (entry with a sufficient permission for the person or one of their organizations)
 * </pre>
 */
public final class AclPredicates {
    private AclPredicates() {
    }

    /**
     * The predicate for entities the context holds at least the required permission on.
     *
     * @param cb
     *         the criteria builder
     * @param query
     *         the query the predicate is added to, for the subquery on the entries
     * @param entity
     *         the access controlled entity: the query's root, or a join to it, e.g. from issues
     *         to their project
     * @param entryClass
     *         the module's subclass of {@link AclEntryBase}
     * @param entityAttribute
     *         the attribute of {@code entryClass} that refers to the entity, e.g. {@code project}
     * @param context
     *         who accesses the entities
     * @param required
     *         the required permission
     * @return the predicate; always true for {@link AccessContext#system()}
     */
    public static <T extends AccessControlled, E extends AclEntryBase> Predicate atLeast(
            final CriteriaBuilder cb, final CommonAbstractCriteria query, final From<?, T> entity,
            final Class<E> entryClass, final String entityAttribute, final AccessContext context,
            final Permission required) {
        final AclFilter filter = AclFilter.of(context, required);
        if (filter.unrestricted()) {
            return cb.conjunction();
        }

        final List<Predicate> anyOf = new ArrayList<>();
        if (filter.visibleToAuthenticated()) {
            anyOf.add(cb.equal(entity.get(AccessControlled.VISIBILITY),
                    Visibility.AUTHENTICATED));
        }
        final Path<Object> ownership = entity.get(AccessControlled.OWNERSHIP);
        filter.personId().ifPresent(personId -> anyOf.add(cb.and(
                cb.equal(ownership.get(Ownership.OWNER_TYPE), PrincipalType.PERSON),
                cb.equal(ownership.get(Ownership.OWNER_ID), personId))));
        if (!filter.ownerOrganizationIds().isEmpty()) {
            anyOf.add(cb.and(
                    cb.equal(ownership.get(Ownership.OWNER_TYPE), PrincipalType.ORGANIZATION),
                    ownership.get(Ownership.OWNER_ID).in(filter.ownerOrganizationIds())));
        }
        if (filter.personId().isPresent() || !filter.entryOrganizationIds().isEmpty()) {
            anyOf.add(cb.exists(entries(cb, query, entity, entryClass, entityAttribute, filter)));
        }
        return anyOf.isEmpty() ? cb.disjunction() : cb.or(anyOf.toArray(Predicate[]::new));
    }

    private static <E extends AclEntryBase> Subquery<UUID> entries(final CriteriaBuilder cb,
            final CommonAbstractCriteria query, final From<?, ?> entity, final Class<E> entryClass,
            final String entityAttribute, final AclFilter filter) {
        final Subquery<UUID> subquery = query.subquery(UUID.class);
        final Root<E> entry = subquery.from(entryClass);

        final List<Predicate> principals = new ArrayList<>();
        filter.personId().ifPresent(personId -> principals.add(cb.and(
                cb.equal(entry.get(AclEntryBase.PRINCIPAL_TYPE), PrincipalType.PERSON),
                cb.equal(entry.get(AclEntryBase.PRINCIPAL_ID), personId))));
        if (!filter.entryOrganizationIds().isEmpty()) {
            principals.add(cb.and(
                    cb.equal(entry.get(AclEntryBase.PRINCIPAL_TYPE), PrincipalType.ORGANIZATION),
                    entry.get(AclEntryBase.PRINCIPAL_ID).in(filter.entryOrganizationIds())));
        }

        return subquery.select(entry.get("id"))
                .where(cb.equal(entry.get(entityAttribute), entity),
                        entry.get(AclEntryBase.PERMISSION).in(filter.entryPermissions()),
                        cb.or(principals.toArray(Predicate[]::new)));
    }
}
