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

import com.cycrilabs.vuestra.projects.api.issues.entity.IssuePriority;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueSortField;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueType;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue_;
import com.cycrilabs.vuestra.projects.core.projects.boundary.ProjectsRepository;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project_;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState_;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class IssuesRepository {
    private static final int BULK_DELETE_BATCH_SIZE = 500;

    private final ProjectsRepository projectsRepository;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("projects")
    EntityManager entityManager;

    public void persistIssue(@NotNull final Project project, @NotNull final Issue entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            project.addIssue(entity);
            entityManager.flush();
        }
    }

    public Stream<Issue> findByFilter(@NotNull final IssuesRequestDTO requestParams) {
        return findByFilter(null, requestParams);
    }

    public Stream<Issue> findByFilter(final String projectSlug,
            @NotNull final IssuesRequestDTO requestParams) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Issue> cq = cb.createQuery(Issue.class);
        final Root<Issue> root = cq.from(Issue.class);

        final Set<Predicate> predicates =
                createPredicatesWithJoin(cb, root, projectSlug, requestParams);

        cq.select(root).where(predicates.toArray(Predicate[]::new))
                .orderBy(createOrderByClauses(cb, root, requestParams));

        final TypedQuery<Issue> query = entityManager.createQuery(cq);
        query.setFirstResult(requestParams.getSkip().intValue());
        if (requestParams.getTop().intValue() > 0) {
            query.setMaxResults(requestParams.getTop().intValue());
        }
        return query.getResultStream();
    }

    public Long countByFilter(@NotNull final IssuesRequestDTO requestParams) {
        return countByFilter(null, requestParams);
    }

    public Long countByFilter(final String projectSlug,
            @NotNull final IssuesRequestDTO requestParams) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> query = cb.createQuery(Long.class);
        final Root<Issue> root = query.from(Issue.class);

        final Set<Predicate> predicates =
                createPredicatesWithJoin(cb, root, projectSlug, requestParams);

        query.select(cb.count(root)).where(predicates.toArray(Predicate[]::new));

        return entityManager.createQuery(query).getSingleResult();
    }

    private Set<Predicate> createPredicatesWithJoin(final CriteriaBuilder cb,
            final Root<Issue> root, final String projectSlug,
            final IssuesRequestDTO requestParams) {
        if ((Objects.isNull(projectSlug) || projectSlug.isBlank()) && (Objects.isNull(
                requestParams.getProjects()) || requestParams.getProjects().isEmpty())) {
            // If no projectSlug is provided, return all issues without filtering by project
            return createPredicates(cb, root, requestParams);
        }

        // Join with Project entity to access projectSlug
        final Join<Issue, Project> projectJoin = root.join(Issue_.PROJECT, JoinType.LEFT);
        final Set<Predicate> predicates = createPredicates(cb, root, requestParams);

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
        return predicates;
    }

    private static boolean isNotEmpty(final Collection<?> values) {
        return Objects.nonNull(values) && !values.isEmpty();
    }

    private List<Order> createOrderByClauses(final CriteriaBuilder cb, final Root<Issue> root,
            final IssuesRequestDTO filterParams) {
        final Order createdOrder = cb.desc(root.get(Issue_.CREATED));

        if (isNotEmpty(filterParams.getOrderBy())) {
            final List<Order> orders = new ArrayList<>(filterParams.getOrderBy()
                    .stream()
                    .map(sort -> {
                        final Expression<?> expression = toSortExpression(cb, root,
                                sort.getField());
                        return sort.getOrder() == SortOrder.DESC
                               ? cb.desc(expression)
                               : cb.asc(expression);
                    })
                    .toList());
            // Tie-breakers to keep the order stable across pages
            orders.add(createdOrder);
            orders.add(cb.asc(root.get(Issue_.ID)));
            return orders;
        }

        if (Objects.isNull(filterParams.getSort()) || filterParams.getSort().isEmpty()) {
            return List.of(createdOrder);
        }

        return filterParams.getSort()
                .stream()
                .map(sortParams -> sortParams.getOrder() == SortOrder.DESC
                                   ? cb.desc(root.get(sortParams.getField()))
                                   : cb.asc(root.get(sortParams.getField()))
                )
                .toList();
    }

    private Expression<?> toSortExpression(final CriteriaBuilder cb, final Root<Issue> root,
            final IssueSortField field) {
        return switch (field) {
            case BUSINESS_ID -> root.get(Issue_.businessId);
            case TITLE -> root.get(Issue_.title);
            case TYPE -> toDeclarationOrder(cb, root.get(Issue_.type), IssueType.values());
            case PRIORITY ->
                    toDeclarationOrder(cb, root.get(Issue_.priority), IssuePriority.values());
            case WORKFLOW_STATE -> root.join(Issue_.workflowState, JoinType.LEFT)
                    .get(WorkflowState_.position);
            case ASSIGNEE -> root.get(Issue_.assignee);
            case START_DATE -> root.get(Issue_.startDate);
            case DUE_DATE -> root.get(Issue_.dueDate);
            case ESTIMATION -> root.get(Issue_.estimation);
            case CREATED -> root.get(Issue_.CREATED);
            case UPDATED -> root.get(Issue_.UPDATED);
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
     * Performs a bulk soft delete on issues by their business IDs.
     * Issues that do not exist are silently ignored.
     * Processes the list in batches to avoid SQL parameter limit issues.
     *
     * @param issueIds List of issue business IDs (UUIDs as strings) to delete
     */
    public void bulkDelete(@NotNull final List<UUID> issueIds) {
        if (issueIds.isEmpty()) {
            return;
        }

        final List<UUID> uuidList = issueIds.stream()
                .filter(Objects::nonNull)
                .toList();
        if (uuidList.isEmpty()) {
            return;
        }

        // Process in batches to avoid SQL parameter limits
        for (int i = 0; i < uuidList.size(); i += BULK_DELETE_BATCH_SIZE) {
            final int end = Math.min(i + BULK_DELETE_BATCH_SIZE, uuidList.size());
            final List<UUID> batch = uuidList.subList(i, end);
            entityManager.createQuery(
                            "UPDATE Issue i SET i.deleted = true WHERE i.id IN :ids AND i.deleted = false")
                    .setParameter("ids", batch)
                    .executeUpdate();
        }
    }
}
