package com.cycrilabs.vuestra.projects.core.issues.boundary;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CommonAbstractCriteria;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuePriority;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueType;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue_;
import com.cycrilabs.vuestra.projects.core.projects.boundary.ProjectsRepository;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project_;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState_;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class IssuesRepository {
    private static final char LIKE_ESCAPE = '\\';
    private static final int FIND_BY_IDS_BATCH_SIZE = 500;

    private final ProjectsRepository projectsRepository;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("projects")
    EntityManager entityManager;

    /**
     * Find the names of those of the given states that issues refer to, except deleted issues and
     * issues of deleted projects.
     */
    @NotNull
    public List<String> findNamesOfUsedStates(@NotNull final List<WorkflowState> states) {
        if (states.isEmpty()) {
            return List.of();
        }
        return entityManager.createQuery(
                        "SELECT DISTINCT s.name FROM Issue i JOIN i.workflowState s "
                                + "LEFT JOIN i.project p WHERE s IN :states "
                                + "AND i.deleted = false AND (p IS NULL OR p.deleted = false) "
                                + "ORDER BY s.name", String.class)
                .setParameter("states", states)
                .getResultList();
    }

    /**
     * Move the deleted issues and the issues of deleted projects from the given states to another
     * one. Like the deletion of a project, this does not add revisions to the issues.
     *
     * @param newState the persisted state to move the issues to, {@code null} for no state
     */
    public void moveDeletedIssues(@NotNull final List<WorkflowState> states,
            final WorkflowState newState) {
        entityManager.createQuery(
                        "UPDATE Issue i SET i.workflowStateId = :newStateId "
                                + "WHERE i.workflowStateId IN :stateIds AND (i.deleted = true "
                                + "OR i.project IN (SELECT p FROM Project p "
                                + "WHERE p.deleted = true))")
                .setParameter("newStateId", newState != null ? newState.getId() : null)
                .setParameter("stateIds", states.stream()
                        .map(WorkflowState::getId)
                        .toList())
                .executeUpdate();
    }

    public void persistIssue(@NotNull final Project project, @NotNull final Issue entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            project.addIssue(entity);
            entityManager.flush();
        }
    }

    /**
     * Find the issues matching the filter in the projects the context may read.
     */
    public Stream<Issue> findByFilter(@NotNull final IssuesRequestDTO requestParams,
            @NotNull final AccessContext context) {
        return findByFilter(null, requestParams, context);
    }

    /**
     * Find the issues of the project matching the filter; the caller checks the access to the
     * project.
     */
    public Stream<Issue> findByFilter(final String projectSlug,
            @NotNull final IssuesRequestDTO requestParams) {
        return findByFilter(projectSlug, requestParams, AccessContext.system());
    }

    private Stream<Issue> findByFilter(final String projectSlug,
            final IssuesRequestDTO requestParams, final AccessContext context) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Issue> cq = cb.createQuery(Issue.class);
        final Root<Issue> root = cq.from(Issue.class);

        final Set<Predicate> predicates =
                createPredicatesWithJoin(cb, cq, root, projectSlug, requestParams, context);

        cq.select(root).where(predicates.toArray(Predicate[]::new))
                .orderBy(createOrderByClauses(cb, root, requestParams));

        final TypedQuery<Issue> query = entityManager.createQuery(cq);
        query.setFirstResult(requestParams.getSkip().intValue());
        if (requestParams.getTop().intValue() > 0) {
            query.setMaxResults(requestParams.getTop().intValue());
        }
        return query.getResultStream();
    }

    /**
     * Count the issues matching the filter in the projects the context may read.
     */
    public Long countByFilter(@NotNull final IssuesRequestDTO requestParams,
            @NotNull final AccessContext context) {
        return countByFilter(null, requestParams, context);
    }

    /**
     * Count the issues of the project matching the filter; the caller checks the access to the
     * project.
     */
    public Long countByFilter(final String projectSlug,
            @NotNull final IssuesRequestDTO requestParams) {
        return countByFilter(projectSlug, requestParams, AccessContext.system());
    }

    private Long countByFilter(final String projectSlug, final IssuesRequestDTO requestParams,
            final AccessContext context) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> query = cb.createQuery(Long.class);
        final Root<Issue> root = query.from(Issue.class);

        final Set<Predicate> predicates =
                createPredicatesWithJoin(cb, query, root, projectSlug, requestParams, context);

        query.select(cb.count(root)).where(predicates.toArray(Predicate[]::new));

        return entityManager.createQuery(query).getSingleResult();
    }

    private Set<Predicate> createPredicatesWithJoin(final CriteriaBuilder cb,
            final CommonAbstractCriteria query, final Root<Issue> root, final String projectSlug,
            final IssuesRequestDTO requestParams, final AccessContext context) {
        if ((Objects.isNull(projectSlug) || projectSlug.isBlank()) && (Objects.isNull(
                requestParams.getProjects()) || requestParams.getProjects().isEmpty())
                && context.isSystem()) {
            // If no projectSlug is provided, return all issues without filtering by project
            return createPredicates(cb, root, requestParams);
        }

        // Join with Project entity to access projectSlug and the project's access
        final Join<Issue, Project> projectJoin = root.join(Issue_.PROJECT, JoinType.INNER);
        final Set<Predicate> predicates = createPredicates(cb, root, requestParams);
        if (!context.isSystem()) {
            predicates.add(ProjectsRepository.accessible(cb, query, projectJoin, context,
                    Permission.READ));
        }

        // Add predicate to filter by projectSlug
        if (Objects.nonNull(requestParams.getProjects()) && !requestParams.getProjects()
                .isEmpty()) {
            predicates.add(projectJoin.get(Project_.ID).in(requestParams.getProjects()));
        } else if (Objects.nonNull(projectSlug) && !projectSlug.isBlank()) {
            predicates.add(cb.equal(projectJoin.get(Project_.SLUG), projectSlug));
        }
        return predicates;
    }

    private Set<Predicate> createPredicates(final CriteriaBuilder cb, final Root<Issue> root,
            final IssuesRequestDTO requestParams) {
        final Set<Predicate> predicates = new HashSet<>();
        predicates.add(cb.equal(root.get(Issue_.deleted), Boolean.FALSE));
        if (isNotEmpty(requestParams.getParents())) {
            predicates.add(root.get(Issue_.PARENT).get(Issue_.ID)
                    .in(requestParams.getParents()));
        }
        if (isNotEmpty(requestParams.getWorkflowStates())) {
            predicates.add(root.get(Issue_.workflowStateId)
                    .in(requestParams.getWorkflowStates()));
        }
        if (isNotEmpty(requestParams.getAssignees())) {
            predicates.add(root.get(Issue_.assignee).in(requestParams.getAssignees()));
        }
        if (isNotEmpty(requestParams.getTypes())) {
            predicates.add(root.get(Issue_.type).in(requestParams.getTypes()));
        }
        if (isNotEmpty(requestParams.getPriorities())) {
            predicates.add(root.get(Issue_.priority).in(requestParams.getPriorities()));
        }
        final List<Predicate> sprintPredicates = new ArrayList<>();
        if (isNotEmpty(requestParams.getSprints())) {
            sprintPredicates.add(root.get(Issue_.sprintId).in(requestParams.getSprints()));
        }
        if (Boolean.TRUE.equals(requestParams.getBacklog())) {
            sprintPredicates.add(cb.isNull(root.get(Issue_.sprintId)));
        }
        if (!sprintPredicates.isEmpty()) {
            predicates.add(cb.or(sprintPredicates.toArray(Predicate[]::new)));
        }
        if (isNotEmpty(requestParams.getCategories())) {
            predicates.add(root.join(Issue_.workflowState, JoinType.INNER)
                    .get(WorkflowState_.category)
                    .in(requestParams.getCategories()));
        }
        if (Objects.nonNull(requestParams.getSearch()) && !requestParams.getSearch().isBlank()) {
            final String pattern =
                    "%" + escapeLike(requestParams.getSearch().strip().toLowerCase()) + "%";
            predicates.add(cb.or(cb.like(cb.lower(root.get(Issue_.title)), pattern, LIKE_ESCAPE),
                    cb.like(cb.lower(root.get(Issue_.businessId)), pattern, LIKE_ESCAPE)));
        }
        return predicates;
    }

    private static boolean isNotEmpty(final Collection<?> values) {
        return Objects.nonNull(values) && !values.isEmpty();
    }

    private List<Order> createOrderByClauses(final CriteriaBuilder cb, final Root<Issue> root,
            final PageRequestDTO filterParams) {
        final Order createdOrder = cb.desc(root.get(Issue_.CREATED));

        if (Objects.isNull(filterParams.getSort()) || filterParams.getSort().isEmpty()) {
            return List.of(createdOrder);
        }

        return filterParams.getSort()
                .stream()
                .map(sortParams -> {
                    final Expression<?> expression =
                            toSortExpression(cb, root, sortParams.getField());
                    return sortParams.getOrder() == SortOrder.DESC
                           ? cb.desc(expression)
                           : cb.asc(expression);
                })
                .toList();
    }

    /**
     * Sorts priorities and types by the declaration order of their enum constants and workflow
     * states by their position within the workflow. Other fields are sorted by their value.
     */
    private Expression<?> toSortExpression(final CriteriaBuilder cb, final Root<Issue> root,
            final String field) {
        return switch (field) {
            case Issue_.PRIORITY ->
                    toDeclarationOrder(cb, root.get(Issue_.priority), IssuePriority.values());
            case Issue_.TYPE -> toDeclarationOrder(cb, root.get(Issue_.type), IssueType.values());
            case Issue_.WORKFLOW_STATE -> root.join(Issue_.workflowState, JoinType.LEFT)
                    .get(WorkflowState_.position);
            default -> root.get(field);
        };
    }

    /**
     * Maps an enum valued attribute to the declaration order of its constants, so that sorting
     * does not depend on how the enum is persisted.
     */
    private static <E extends Enum<E>> Expression<Integer> toDeclarationOrder(
            final CriteriaBuilder cb, final Expression<E> attribute, final E[] constants) {
        CriteriaBuilder.SimpleCase<E, Integer> selectCase = cb.selectCase(attribute);
        for (final E constant : constants) {
            selectCase = selectCase.when(constant, constant.ordinal());
        }
        return selectCase.otherwise(constants.length);
    }

    @NotNull
    public Issue findOne(@NotNull final String projectSlug, @NotNull final String businessId)
            throws DataNotFoundException {
        final Project project = projectsRepository.findBySlug(projectSlug);
        try {
            return entityManager.createNamedQuery(Issue.FIND_BY_PROJECT_AND_BUSINESS_ID,
                            Issue.class)
                    .setParameter(Issue.COLUMN_PROJECT_ID, project.getId())
                    .setParameter(Issue.COLUMN_DELETED, Boolean.FALSE)
                    .setParameter(Issue.COLUMN_BUSINESS_ID, businessId)
                    .getSingleResult();
        } catch (final NoResultException e) {
            throw new DataNotFoundException(
                    MessageFormat.format("Issue \"{0}\" not found.", businessId));
        }
    }

    @NotNull
    public Issue findById(@NotNull final UUID id) throws DataNotFoundException {
        final Issue issue = entityManager.find(Issue.class, id);
        if (issue == null || issue.isDeleted()) {
            throw new DataNotFoundException(
                    MessageFormat.format("Issue with ID \"{0}\" not found.", id));
        }
        return issue;
    }

    public void delete(@NotNull final String projectSlug, @NotNull final String businessId)
            throws DataNotFoundException {
        final Issue entity = findOne(projectSlug, businessId);
        entity.setDeleted(true);
    }

    /**
     * Find the greatest rank of the issues, including deleted ones, of the given project.
     *
     * @return the greatest rank, {@code null} if the project has no issues
     */
    public String findLastRank(@NotNull final Project project) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<String> query = cb.createQuery(String.class);
        final Root<Issue> root = query.from(Issue.class);
        query.select(cb.greatest(root.get(Issue_.rank)))
                .where(cb.equal(root.get(Issue_.project), project));
        return entityManager.createQuery(query).getSingleResult();
    }

    /**
     * Find the rank of the issue of the project directly before the given rank, ignoring the
     * given issue.
     *
     * @return the greatest rank less than the given one, {@code null} if there is none
     */
    public String findRankBefore(@NotNull final Project project, @NotNull final String rank,
            @NotNull final Issue ignored) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<String> query = cb.createQuery(String.class);
        final Root<Issue> root = query.from(Issue.class);
        query.select(cb.greatest(root.get(Issue_.rank)))
                .where(cb.equal(root.get(Issue_.project), project),
                        cb.lessThan(root.get(Issue_.rank), rank),
                        cb.notEqual(root.get(Issue_.id), ignored.getId()));
        return entityManager.createQuery(query).getSingleResult();
    }

    /**
     * Find the rank of the issue of the project directly after the given rank, ignoring the given
     * issue.
     *
     * @return the least rank greater than the given one, {@code null} if there is none
     */
    public String findRankAfter(@NotNull final Project project, @NotNull final String rank,
            @NotNull final Issue ignored) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<String> query = cb.createQuery(String.class);
        final Root<Issue> root = query.from(Issue.class);
        query.select(cb.least(root.get(Issue_.rank)))
                .where(cb.equal(root.get(Issue_.project), project),
                        cb.greaterThan(root.get(Issue_.rank), rank),
                        cb.notEqual(root.get(Issue_.id), ignored.getId()));
        return entityManager.createQuery(query).getSingleResult();
    }

    /**
     * Find all issues, including deleted ones, planned in the given sprint.
     */
    @NotNull
    public List<Issue> findAllBySprint(@NotNull final UUID sprintId) {
        return entityManager.createQuery("SELECT i FROM Issue i WHERE i.sprintId = :sprintId",
                        Issue.class)
                .setParameter("sprintId", sprintId)
                .getResultList();
    }

    /**
     * Finds the issues, except deleted ones, with the given IDs. Looks them up in batches to stay
     * below the SQL parameter limit.
     */
    @NotNull
    /**
     * The ids of the given issues whose project the context holds at least the required
     * permission on; issues that do not exist are left out.
     */
    public Set<UUID> findAccessibleIds(@NotNull final Collection<UUID> ids,
            @NotNull final AccessContext context, @NotNull final Permission required) {
        if (ids.isEmpty()) {
            return Set.of();
        }
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<UUID> query = cb.createQuery(UUID.class);
        final Root<Issue> root = query.from(Issue.class);
        final Join<Issue, Project> project = root.join(Issue_.PROJECT, JoinType.INNER);
        query.select(root.get(Issue_.id)).where(root.get(Issue_.id).in(ids),
                cb.equal(root.get(Issue_.deleted), Boolean.FALSE),
                ProjectsRepository.accessible(cb, query, project, context, required));
        return new HashSet<>(entityManager.createQuery(query).getResultList());
    }

    public List<Issue> findAllByIds(@NotNull final Collection<UUID> ids) {
        final List<UUID> idList = ids.stream().filter(Objects::nonNull).distinct().toList();
        final List<Issue> issues = new ArrayList<>();
        for (int i = 0; i < idList.size(); i += FIND_BY_IDS_BATCH_SIZE) {
            final List<UUID> batch =
                    idList.subList(i, Math.min(i + FIND_BY_IDS_BATCH_SIZE, idList.size()));
            issues.addAll(entityManager.createQuery(
                            "SELECT i FROM Issue i WHERE i.id IN :ids AND i.deleted = false",
                            Issue.class)
                    .setParameter("ids", batch)
                    .getResultList());
        }
        return issues;
    }

    /** Escapes the wildcards of LIKE, so the text matches literally. */
    private static String escapeLike(final String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
