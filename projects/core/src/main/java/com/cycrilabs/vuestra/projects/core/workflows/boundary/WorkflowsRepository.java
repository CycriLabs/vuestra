package com.cycrilabs.vuestra.projects.core.workflows.boundary;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.projects.core.access.control.WorkflowAccessRules;
import com.cycrilabs.vuestra.projects.core.projects.boundary.ProjectsRepository;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project_;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow_;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class WorkflowsRepository {
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("projects")
    EntityManager entityManager;

    @Transactional
    public void persistWorkflow(final Workflow entity) throws DuplicateEntityKeyException {
        final Workflow existingEntity = find(entity.getName());
        if (existingEntity != null) {
            throw new DuplicateEntityKeyException(
                    MessageFormat.format("Workflow \"{0}\" already exists.", entity.getName()));
        }

        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.persist(entity);
        }
    }

    public void flush() {
        entityManager.flush();
    }

    @NotNull
    public Workflow findById(@NotNull final UUID id) throws DataNotFoundException {
        final Workflow entity = entityManager.find(Workflow.class, id);
        if (entity == null || entity.isDeleted()) {
            throw new DataNotFoundException(
                    MessageFormat.format("Workflow \"{0}\" not found.", id));
        }
        return entity;
    }

    public Workflow find(@NotNull final String name) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Workflow> cq = cb.createQuery(Workflow.class);
        final Root<Workflow> root = cq.from(Workflow.class);

        cq.select(root).where(
                cb.equal(root.get(Workflow_.NAME), name),
                cb.equal(root.get(Workflow_.DELETED), Boolean.FALSE)
        );

        final List<Workflow> results = entityManager.createQuery(cq).getResultList();
        return results.isEmpty() ? null : results.getFirst();
    }

    /**
     * Find the workflows matching the filter that the user may read.
     */
    @NotNull
    public List<Workflow> findByFilter(final PageRequestDTO filterParams,
            final AccessContext context, final boolean managesWorkflows) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Workflow> cq = cb.createQuery(Workflow.class);
        final Root<Workflow> root = cq.from(Workflow.class);

        final Set<Predicate> predicates = createPredicates(cb, root);
        predicates.add(readable(cb, cq, root, context, managesWorkflows));

        cq.select(root).where(predicates.toArray(Predicate[]::new))
                .orderBy(createOrderByClauses(cb, root, filterParams));

        final TypedQuery<Workflow> query = entityManager.createQuery(cq);
        query.setFirstResult(filterParams.getSkip().intValue());
        if (filterParams.getTop().intValue() > 0) {
            query.setMaxResults(filterParams.getTop().intValue());
        }
        return query.getResultList();
    }

    /**
     * Count the workflows that the user may read.
     */
    @NotNull
    public Long countByFilter(final AccessContext context, final boolean managesWorkflows) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        final CriteriaQuery<Long> query = cb.createQuery(Long.class);
        final Root<Workflow> root = query.from(Workflow.class);

        final Set<Predicate> predicates = createPredicates(cb, root);
        predicates.add(readable(cb, query, root, context, managesWorkflows));

        query.select(cb.count(root)).where(predicates.toArray(Predicate[]::new));

        return entityManager.createQuery(query).getSingleResult();
    }

    /**
     * The predicate for workflows the user may read; the same rules as
     * {@link WorkflowAccessRules#requireRead}:
     * <pre>
     * standard
     * OR EXISTS (project that uses it and the user may read)
     * OR not used by exactly one project (only with workflows.manage)
     * OR created by the person AND not used by a project
     * </pre>
     */
    private static Predicate readable(final CriteriaBuilder cb, final CriteriaQuery<?> query,
            final Root<Workflow> workflow, final AccessContext context,
            final boolean managesWorkflows) {
        final List<Predicate> anyOf = new ArrayList<>();
        anyOf.add(cb.isTrue(workflow.get(Workflow_.standard)));

        final Subquery<UUID> readableProjects = query.subquery(UUID.class);
        final Root<Project> project = readableProjects.from(Project.class);
        anyOf.add(cb.exists(readableProjects.select(project.get(Project_.id))
                .where(uses(cb, project, workflow), ProjectsRepository.accessible(cb,
                        readableProjects, project, context, Permission.READ))));

        final Subquery<Long> projectsCount = query.subquery(Long.class);
        final Root<Project> countedProject = projectsCount.from(Project.class);
        projectsCount.select(cb.count(countedProject)).where(uses(cb, countedProject, workflow));
        if (managesWorkflows) {
            anyOf.add(cb.notEqual(projectsCount, 1L));
        } else {
            context.personId().ifPresent(personId -> anyOf.add(cb.and(
                    cb.equal(workflow.get(Workflow_.creator), personId.toString()),
                    cb.equal(projectsCount, 0L))));
        }
        return cb.or(anyOf.toArray(Predicate[]::new));
    }

    private static Predicate uses(final CriteriaBuilder cb, final Root<Project> project,
            final Root<Workflow> workflow) {
        return cb.and(cb.equal(project.get(Project_.workflow), workflow),
                cb.isFalse(project.get(Project_.deleted)));
    }

    private Set<Predicate> createPredicates(final CriteriaBuilder cb,
            final Root<Workflow> root) {
        final Set<Predicate> predicates = new HashSet<>();
        predicates.add(cb.equal(root.get(Workflow_.DELETED), Boolean.FALSE));
        return predicates;
    }

    private List<Order> createOrderByClauses(final CriteriaBuilder cb, final Root<Workflow> root,
            final PageRequestDTO filterParams) {
        final Order defaultOrder = cb.desc(root.get(Workflow_.CREATED));

        if (filterParams.getSort() == null || filterParams.getSort().isEmpty()) {
            return List.of(defaultOrder);
        }

        return filterParams.getSort()
                .stream()
                .map(sortParams -> sortParams.getOrder() == SortOrder.DESC
                                   ? cb.desc(root.get(sortParams.getField()))
                                   : cb.asc(root.get(sortParams.getField()))
                )
                .toList();
    }
}
