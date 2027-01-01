package com.cycrilabs.vuestra.projects.core.projects.boundary;

import java.text.MessageFormat;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CommonAbstractCriteria;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AclPredicates;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectsRequestDTO;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.projects.entity.ProjectAclEntry;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project_;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;
import com.cycrilabs.vuestra.utility.strings.Slugifier;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class ProjectsRepository {
    private static final char LIKE_ESCAPE = '\\';
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("projects")
    EntityManager entityManager;

    @Transactional
    public void persistProject(final Project entity) throws DuplicateEntityKeyException {
        final String slug = Slugifier.slugify(entity.getTitle());
        final Project existingEntity = find(slug);
        if (existingEntity != null) {
            throw new DuplicateEntityKeyException(
                    MessageFormat.format("Project \"{0}\" already exists.", slug));
        }

        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.persist(entity);
        }
    }

    @NotNull
    public Project findBySlug(@NotNull final String slug) throws DataNotFoundException {
        final Project entity = find(slug);
        if (entity == null || entity.isDeleted()) {
            throw new DataNotFoundException(
                    MessageFormat.format("Project \"{0}\" not found.", slug));
        }
        return entity;
    }

    public Project find(@NotNull final String slug) {
        try {
            final Project project =
                    entityManager.createNamedQuery(Project.FIND_BY_SLUG, Project.class)
                            .setParameter(Project.COLUMN_SLUG, slug)
                            .getSingleResult();
            if (project.isDeleted()) {
                return null;
            }
            return project;
        } catch (final NoResultException e) {
            return null;
        }
    }

    /**
     * Find the projects matching the filter that the context may read.
     */
    @NotNull
    public List<Project> findByFilter(final ProjectsRequestDTO filterParams,
            final AccessContext context) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Project> cq = cb.createQuery(Project.class);
        final Root<Project> root = cq.from(Project.class);

        final Set<Predicate> predicates = createPredicates(cb, root, filterParams);
        predicates.add(accessible(cb, cq, root, context, Permission.READ));

        cq.select(root).where(predicates.toArray(Predicate[]::new))
                .orderBy(createOrderByClauses(cb, root, filterParams));

        final TypedQuery<Project> query = entityManager.createQuery(cq);
        query.setFirstResult(filterParams.getSkip().intValue());
        if (filterParams.getTop().intValue() > 0) {
            query.setMaxResults(filterParams.getTop().intValue());
        }
        return query.getResultList();
    }

    /**
     * Count the projects matching the filter that the context may read.
     */
    @NotNull
    public Long countByFilter(final ProjectsRequestDTO filterParams,
            final AccessContext context) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        final CriteriaQuery<Long> query = cb.createQuery(Long.class);
        final Root<Project> root = query.from(Project.class);

        final Set<Predicate> predicates = createPredicates(cb, root, filterParams);
        predicates.add(accessible(cb, query, root, context, Permission.READ));

        query.select(cb.count(root)).where(predicates.toArray(Predicate[]::new));

        return entityManager.createQuery(query).getSingleResult();
    }

    /**
     * The slugs of the given ones whose project the context holds at least the required permission
     * on; projects that do not exist are left out.
     */
    public Set<String> findAccessibleSlugs(@NotNull final Collection<String> slugs,
            @NotNull final AccessContext context, @NotNull final Permission required) {
        if (slugs.isEmpty()) {
            return Set.of();
        }
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<String> query = cb.createQuery(String.class);
        final Root<Project> root = query.from(Project.class);
        query.select(root.get(Project_.slug)).where(root.get(Project_.slug).in(slugs),
                cb.equal(root.get(Project_.DELETED), Boolean.FALSE),
                accessible(cb, query, root, context, required));
        return new HashSet<>(entityManager.createQuery(query).getResultList());
    }

    /**
     * Find all projects that use the workflow, whoever may read them; deleted ones are left out.
     */
    @NotNull
    public List<Project> findAllByWorkflow(@NotNull final Workflow workflow) {
        return entityManager.createQuery(
                        "SELECT p FROM Project p WHERE p.workflow = :workflow AND p.deleted = false",
                        Project.class)
                .setParameter("workflow", workflow)
                .getResultList();
    }

    /**
     * Find all projects that use one of the workflows, whoever may read them, by the ID of their
     * workflow; deleted projects and workflows that no project uses are left out.
     */
    @NotNull
    public Map<UUID, List<Project>> findAllByWorkflows(
            @NotNull final Collection<Workflow> workflows) {
        if (workflows.isEmpty()) {
            return Map.of();
        }
        return entityManager.createQuery(
                        "SELECT p FROM Project p WHERE p.workflow IN :workflows AND p.deleted = false",
                        Project.class)
                .setParameter("workflows", workflows)
                .getResultStream()
                .collect(Collectors.groupingBy(Project::getWorkflowId));
    }

    /**
     * The predicate for projects the context holds at least the required permission on; also
     * usable for joins to projects.
     */
    public static Predicate accessible(final CriteriaBuilder cb,
            final CommonAbstractCriteria query, final From<?, Project> project,
            final AccessContext context, final Permission required) {
        return AclPredicates.atLeast(cb, query, project, ProjectAclEntry.class,
                ProjectAclEntry.PROJECT, context, required);
    }

    private Set<Predicate> createPredicates(final CriteriaBuilder cb, final Root<Project> root,
            final ProjectsRequestDTO filterParams) {
        final Set<Predicate> predicates = new HashSet<>();
        if (Objects.nonNull(filterParams.getTitle()) && !filterParams.getTitle()
                .isBlank()) {
            predicates.add(cb.like(cb.lower(root.get(Project_.TITLE)),
                    "%" + escapeLike(filterParams.getTitle().toLowerCase()) + "%", LIKE_ESCAPE));
        }
        if (Objects.nonNull(filterParams.getStates()) && !filterParams.getStates().isEmpty()) {
            predicates.add(root.get(Project_.STATE).in(filterParams.getStates()));
        }
        if (Objects.nonNull(filterParams.getTypes()) && !filterParams.getTypes().isEmpty()) {
            predicates.add(root.get(Project_.TYPE).in(filterParams.getTypes()));
        }
        predicates.add(cb.equal(root.get(Project_.DELETED), Boolean.FALSE));
        return predicates;
    }

    private List<Order> createOrderByClauses(final CriteriaBuilder cb, final Root<Project> root,
            final ProjectsRequestDTO filterParams) {
        final Order issueDateOrder = cb.desc(root.get(Project_.CREATED));

        if (Objects.isNull(filterParams.getSort()) || filterParams.getSort().isEmpty()) {
            return List.of(issueDateOrder);
        }

        return filterParams.getSort()
                .stream()
                .map(sortParams -> sortParams.getOrder() == SortOrder.DESC
                                   ? cb.desc(root.get(sortParams.getField()))
                                   : cb.asc(root.get(sortParams.getField()))
                )
                .toList();
    }

    public List<String> findProjectAssignees(final Project entity,
            final PageRequestDTO requestParams) {
        final String query =
                "SELECT DISTINCT i.assignee FROM Issue i WHERE i.project = :project AND i.assignee IS NOT NULL ORDER BY i.assignee ASC";
        final TypedQuery<String> typedQuery = entityManager.createQuery(query, String.class);
        typedQuery.setParameter("project", entity);
        typedQuery.setFirstResult(requestParams.getSkip().intValue());
        if (requestParams.getTop().intValue() > 0) {
            typedQuery.setMaxResults(requestParams.getTop().intValue());
        }
        return typedQuery.getResultList();
    }

    public Long countProjectAssignees(final Project entity) {
        final String query =
                "SELECT COUNT(DISTINCT i.assignee) FROM Issue i WHERE i.project = :project AND i.assignee IS NOT NULL";
        final TypedQuery<Long> typedQuery = entityManager.createQuery(query, Long.class);
        typedQuery.setParameter("project", entity);
        return typedQuery.getSingleResult();
    }

    public void softDeleteProjectIssues(@NotNull final Project entity) {
        final String query =
                "UPDATE Issue i SET i.deleted = true WHERE i.project = :project";
        entityManager.createQuery(query)
                .setParameter("project", entity)
                .executeUpdate();
    }

    /** Escapes the wildcards of LIKE, so the text matches literally. */
    private static String escapeLike(final String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
