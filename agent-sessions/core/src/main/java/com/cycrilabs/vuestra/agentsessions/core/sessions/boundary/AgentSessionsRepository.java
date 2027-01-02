package com.cycrilabs.vuestra.agentsessions.core.sessions.boundary;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CommonAbstractCriteria;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AclPredicates;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionsRequestDTO;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSessionAclEntry;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSessionLink;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSessionLinkOrigin;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSessionLink_;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession_;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.LinkTarget;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.SessionTokens;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.TokenUsage;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.TokenUsage_;
import com.cycrilabs.vuestra.jpa.ext.control.LikePatterns;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequestScoped
public class AgentSessionsRepository {
    @Inject
    @PersistenceUnit("agent-sessions")
    EntityManager entityManager;

    /**
     * Serializes the uploads of a session and its transfer to the owner until the end of the
     * current transaction, also while the owner has no such session yet. To avoid deadlocks, take
     * this lock before the one of a row, and only one of each.
     * <p>
     * The external ID comes from the user, but needs no escaping: it is only part of a bound
     * parameter. As it is the last part of the text, two sessions never share one. If the hashes of
     * two texts are the same, their uploads merely wait for each other; {@link #findForUpdate}
     * compares owner and external ID themselves.
     */
    public void lock(final Principal owner, final String externalId) {
        entityManager.createNativeQuery(
                        "SELECT pg_advisory_xact_lock(hashtextextended(:session, 0))")
                .setParameter("session", "agent-session:" + owner.type() + ":" + owner.id() + ":"
                        + externalId)
                .getResultList();
    }

    /**
     * Find a session to change it; it cannot be deleted until the end of the transaction.
     */
    public Optional<AgentSession> findForUpdate(final Principal owner, final String externalId) {
        return entityManager.createQuery("""
                        SELECT s FROM AgentSession s
                        WHERE s.ownership.ownerType = :ownerType
                        AND s.ownership.ownerId = :ownerId
                        AND s.externalId = :externalId""", AgentSession.class)
                .setParameter("ownerType", owner.type())
                .setParameter("ownerId", owner.id())
                .setParameter("externalId", externalId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultStream()
                .findFirst();
    }

    public AgentSession findById(final UUID id) throws DataNotFoundException {
        return require(entityManager.find(AgentSession.class, id), id);
    }

    /**
     * Find a session to change its access or links. Uploads and other changes of the session wait
     * until the end of the transaction, as each of them writes the complete row.
     */
    public AgentSession findByIdForUpdate(final UUID id) throws DataNotFoundException {
        return require(entityManager.find(AgentSession.class, id,
                LockModeType.PESSIMISTIC_WRITE), id);
    }

    /**
     * The external ID of a session, which never changes, without loading the session.
     */
    public String findExternalId(final UUID id) throws DataNotFoundException {
        return require(entityManager.createQuery(
                        "SELECT s.externalId FROM AgentSession s WHERE s.id = :id", String.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null), id);
    }

    /**
     * Find the session of the same owner that the session names as its parent, whoever may read it.
     */
    public Optional<AgentSession> findParent(final AgentSession session) {
        if (session.getParentExternalId() == null) {
            return Optional.empty();
        }
        final Principal owner = session.getOwnership().owner();
        return entityManager.createQuery("""
                        SELECT s FROM AgentSession s
                        WHERE s.ownership.ownerType = :ownerType
                        AND s.ownership.ownerId = :ownerId
                        AND s.externalId = :externalId""", AgentSession.class)
                .setParameter("ownerType", owner.type())
                .setParameter("ownerId", owner.id())
                .setParameter("externalId", session.getParentExternalId())
                .getResultStream()
                .findFirst();
    }

    /**
     * Whether the owner has a session with the external ID; does not wait for changes of it.
     */
    public boolean exists(final Principal owner, final String externalId) {
        return entityManager.createQuery("""
                        SELECT COUNT(s) FROM AgentSession s
                        WHERE s.ownership.ownerType = :ownerType
                        AND s.ownership.ownerId = :ownerId
                        AND s.externalId = :externalId""", Long.class)
                .setParameter("ownerType", owner.type())
                .setParameter("ownerId", owner.id())
                .setParameter("externalId", externalId)
                .getSingleResult() > 0;
    }

    /**
     * Delete a session; if it is deleted twice at the same time, the second call does not find it.
     */
    public void delete(final UUID id) throws DataNotFoundException {
        entityManager.remove(findByIdForUpdate(id));
    }

    private static <T> T require(final T found, final UUID id) throws DataNotFoundException {
        if (found == null) {
            // the same message as AccessGuard for sessions the user may not read
            throw new DataNotFoundException(
                    MessageFormat.format("{0} \"{1}\" not found.", AgentSession.NAME, id));
        }
        return found;
    }

    public void persist(final AgentSession session) {
        entityManager.persist(session);
        entityManager.flush();
    }

    /**
     * Find the sessions matching the filter that the context may read.
     *
     * @param link
     *         the target of the link filter, {@code null} without one
     */
    public List<AgentSession> findByFilter(final AgentSessionsRequestDTO filter,
            final LinkTarget link, final AccessContext context) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<AgentSession> cq = cb.createQuery(AgentSession.class);
        final Root<AgentSession> root = cq.from(AgentSession.class);
        cq.select(root)
                .where(createPredicates(cb, cq, root, filter, link, context))
                .orderBy(createOrderByClauses(cb, root, filter));

        final TypedQuery<AgentSession> query = entityManager.createQuery(cq);
        query.setFirstResult(filter.getSkip().intValue());
        if (filter.getTop().intValue() > 0) {
            query.setMaxResults(filter.getTop().intValue());
        }
        return query.getResultList();
    }

    /**
     * Count the sessions matching the filter that the context may read.
     */
    public Long countByFilter(final AgentSessionsRequestDTO filter, final LinkTarget link,
            final AccessContext context) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        final Root<AgentSession> root = cq.from(AgentSession.class);
        cq.select(cb.count(root)).where(createPredicates(cb, cq, root, filter, link, context));
        return entityManager.createQuery(cq).getSingleResult();
    }

    /**
     * Find what statistics need of the sessions matching the filter that the context may read,
     * without loading the sessions themselves. Paging and sort of the filter have no effect.
     */
    public List<SessionTokens> findTokensByFilter(final AgentSessionsRequestDTO filter,
            final LinkTarget link, final AccessContext context) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<SessionTokens> cq = cb.createQuery(SessionTokens.class);
        final Root<AgentSession> root = cq.from(AgentSession.class);
        cq.select(cb.construct(SessionTokens.class,
                        root.get(AgentSession_.startTime),
                        root.get(AgentSession_.agentRole),
                        root.get(AgentSession_.repository),
                        root.get(AgentSession_.model),
                        root.get(AgentSession_.tokenUsage)))
                .where(createPredicates(cb, cq, root, filter, link, context));
        return entityManager.createQuery(cq).getResultList();
    }

    /**
     * Find the sessions with the most tokens among those matching the filter that the context may
     * read, then the latest start; sessions without any token number are left out.
     */
    public List<AgentSession> findTopByTokens(final AgentSessionsRequestDTO filter,
            final LinkTarget link, final AccessContext context, final int limit) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<AgentSession> cq = cb.createQuery(AgentSession.class);
        final Root<AgentSession> root = cq.from(AgentSession.class);
        cq.select(root)
                .where(cb.and(createPredicates(cb, cq, root, filter, link, context)),
                        cb.not(hasNoTokens(cb, root)))
                .orderBy(cb.desc(totalTokens(cb, root)),
                        cb.desc(root.get(AgentSession_.startTime)),
                        cb.asc(root.get(AgentSession_.id)));
        return entityManager.createQuery(cq).setMaxResults(limit).getResultList();
    }

    private static Predicate[] createPredicates(final CriteriaBuilder cb,
            final CommonAbstractCriteria query, final Root<AgentSession> root,
            final AgentSessionsRequestDTO filter, final LinkTarget link,
            final AccessContext context) {
        final List<Predicate> predicates = new ArrayList<>();
        predicates.add(AclPredicates.atLeast(cb, query, root, AgentSessionAclEntry.class,
                AgentSessionAclEntry.SESSION, context, requiredPermission(filter)));
        if (isNotBlank(filter.getSearch())) {
            final String pattern = LikePatterns.contains(
                    filter.getSearch().toLowerCase(Locale.ROOT));
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get(AgentSession_.title)), pattern,
                            LikePatterns.ESCAPE),
                    cb.like(cb.lower(root.get(AgentSession_.handoffSummary)), pattern,
                            LikePatterns.ESCAPE)));
        }
        if (isNotBlank(filter.getRepository())) {
            predicates.add(cb.equal(cb.lower(root.get(AgentSession_.repository)),
                    filter.getRepository().toLowerCase(Locale.ROOT)));
        }
        if (isNotBlank(filter.getBranch())) {
            predicates.add(cb.equal(root.get(AgentSession_.branch), filter.getBranch()));
        }
        final Set<String> agentRoles = notBlank(filter.getAgentRoles());
        if (!agentRoles.isEmpty()) {
            predicates.add(root.get(AgentSession_.agentRole).in(agentRoles));
        }
        if (isNotEmpty(filter.getStatuses())) {
            predicates.add(root.get(AgentSession_.status).in(filter.getStatuses()));
        }
        if (filter.getStartedFrom() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get(AgentSession_.startTime),
                    filter.getStartedFrom()));
        }
        if (filter.getStartedTo() != null) {
            predicates.add(cb.lessThan(root.get(AgentSession_.startTime), filter.getStartedTo()));
        }
        if (link != null) {
            predicates.add(cb.exists(linksTo(cb, query, root, link)));
            if (link.issueId() != null && !filter.isLinkedIssueReadable()) {
                // others must not learn that the session refers to the issue
                predicates.add(AclPredicates.atLeast(cb, query, root, AgentSessionAclEntry.class,
                        AgentSessionAclEntry.SESSION, context, Permission.MANAGE));
            }
        }
        if (filter.getParentId() != null) {
            predicates.add(cb.exists(
                    readableParent(cb, query, root, filter.getParentId(), context)));
        }
        return predicates.toArray(Predicate[]::new);
    }

    /**
     * The session with the ID, if it is the parent of the child and the context may read it.
     */
    private static Subquery<UUID> readableParent(final CriteriaBuilder cb,
            final CommonAbstractCriteria query, final Root<AgentSession> child,
            final UUID parentId, final AccessContext context) {
        final Subquery<UUID> subquery = query.subquery(UUID.class);
        final Root<AgentSession> parent = subquery.from(AgentSession.class);
        final Path<Ownership> parentOwner = parent.get(AgentSession_.ownership);
        final Path<Ownership> childOwner = child.get(AgentSession_.ownership);
        return subquery.select(parent.get(AgentSession_.id))
                .where(cb.equal(parent.get(AgentSession_.id), parentId),
                        cb.equal(parentOwner.get(Ownership.OWNER_TYPE),
                                childOwner.get(Ownership.OWNER_TYPE)),
                        cb.equal(parentOwner.get(Ownership.OWNER_ID),
                                childOwner.get(Ownership.OWNER_ID)),
                        cb.equal(parent.get(AgentSession_.externalId),
                                child.get(AgentSession_.parentExternalId)),
                        AclPredicates.atLeast(cb, subquery, parent, AgentSessionAclEntry.class,
                                AgentSessionAclEntry.SESSION, context, Permission.READ));
    }

    /**
     * The visible links of the session to the target.
     */
    private static Subquery<UUID> linksTo(final CriteriaBuilder cb,
            final CommonAbstractCriteria query, final Root<AgentSession> session,
            final LinkTarget target) {
        final Subquery<UUID> subquery = query.subquery(UUID.class);
        final Root<AgentSessionLink> link = subquery.from(AgentSessionLink.class);
        return subquery.select(link.get(AgentSessionLink_.id))
                .where(cb.equal(link.get(AgentSessionLink_.session), session),
                        cb.notEqual(link.get(AgentSessionLink_.origin),
                                AgentSessionLinkOrigin.REMOVED),
                        cb.equal(link.get(AgentSessionLink_.type), target.type()),
                        target.url() != null
                        ? cb.equal(link.get(AgentSessionLink_.url), target.url())
                        : cb.equal(link.get(AgentSessionLink_.issueId), target.issueId()));
    }

    /**
     * Sorts by the requested fields, by default the latest start first; the ID keeps pages stable.
     */
    private static List<Order> createOrderByClauses(final CriteriaBuilder cb,
            final Root<AgentSession> root, final AgentSessionsRequestDTO filter) {
        final List<Order> orders = new ArrayList<>();
        if (isNotEmpty(filter.getSort())) {
            for (final SortRequestDTO sort : filter.getSort()) {
                final Expression<?> value =
                        AgentSessionsRequestDTO.SORT_TOTAL_TOKENS.equals(sort.getField())
                        ? totalTokens(cb, root)
                        : root.get(sort.getField());
                orders.add(sort.getOrder() == SortOrder.DESC ? cb.desc(value) : cb.asc(value));
            }
        } else {
            orders.add(cb.desc(root.get(AgentSession_.startTime)));
        }
        orders.add(cb.asc(root.get(AgentSession_.id)));
        return orders;
    }

    /**
     * The sum of the token numbers, a missing one as 0. Sessions without any number get -1, so that
     * they are also behind those that used 0 tokens.
     */
    private static Expression<BigDecimal> totalTokens(final CriteriaBuilder cb,
            final Root<AgentSession> root) {
        final Expression<BigDecimal> sum = tokenNumbers(root).stream()
                // the sum can exceed a BIGINT, which would fail the query
                .map(number -> cb.toBigDecimal(cb.coalesce(number, Long.valueOf(0))))
                .reduce(cb::sum)
                .orElseThrow();
        return cb.<BigDecimal> selectCase()
                .when(hasNoTokens(cb, root), BigDecimal.ONE.negate())
                .otherwise(sum);
    }

    private static Predicate hasNoTokens(final CriteriaBuilder cb,
            final Root<AgentSession> root) {
        return cb.and(tokenNumbers(root).stream().map(cb::isNull).toArray(Predicate[]::new));
    }

    private static List<Path<Long>> tokenNumbers(final Root<AgentSession> root) {
        final Path<TokenUsage> usage = root.get(AgentSession_.tokenUsage);
        return List.of(usage.get(TokenUsage_.input), usage.get(TokenUsage_.output),
                usage.get(TokenUsage_.cacheRead), usage.get(TokenUsage_.cacheWrite));
    }

    /**
     * The permission a session needs to match; at least {@code READ}.
     */
    static Permission requiredPermission(final AgentSessionsRequestDTO filter) {
        return filter.getPermission() == null ? Permission.READ : filter.getPermission();
    }

    /**
     * The values of a filter that are not blank; blank ones count as missing.
     */
    static Set<String> notBlank(final Set<String> values) {
        return values == null
               ? Set.of()
               : values.stream().filter(AgentSessionsRepository::isNotBlank)
                       .collect(Collectors.toSet());
    }

    private static boolean isNotBlank(final String value) {
        return value != null && !value.isBlank();
    }

    private static boolean isNotEmpty(final Collection<?> values) {
        return values != null && !values.isEmpty();
    }
}
