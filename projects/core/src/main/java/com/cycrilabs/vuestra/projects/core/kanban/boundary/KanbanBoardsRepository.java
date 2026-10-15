package com.cycrilabs.vuestra.projects.core.kanban.boundary;

import java.text.MessageFormat;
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
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard_;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project_;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class KanbanBoardsRepository {
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("projects")
    EntityManager entityManager;

    public void persistBoard(@NotNull final KanbanBoard entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.persist(entity);
        }
    }

    public void flush() {
        entityManager.flush();
    }

    @NotNull
    public KanbanBoard findOne(@NotNull final String projectSlug, @NotNull final UUID boardId)
            throws DataNotFoundException {
        final KanbanBoard entity = entityManager.find(KanbanBoard.class, boardId);
        if (entity == null || entity.isDeleted()
                || !projectSlug.equals(entity.getProject().getSlug())) {
            throw new DataNotFoundException(MessageFormat.format(
                    "Kanban board \"{0}\" not found in project \"{1}\".", boardId, projectSlug));
        }
        return entity;
    }

    /**
     * Find all boards, including deleted ones, of the projects using the given workflow.
     */
    @NotNull
    public List<KanbanBoard> findAllByWorkflow(@NotNull final Workflow workflow) {
        return entityManager.createQuery(
                        "SELECT b FROM KanbanBoard b WHERE b.project.workflow = :workflow",
                        KanbanBoard.class)
                .setParameter("workflow", workflow)
                .getResultList();
    }

    /**
     * Find all boards, including deleted ones, of the given project.
     */
    @NotNull
    public List<KanbanBoard> findAllByProject(@NotNull final Project project) {
        return entityManager.createQuery(
                        "SELECT b FROM KanbanBoard b WHERE b.project = :project",
                        KanbanBoard.class)
                .setParameter("project", project)
                .getResultList();
    }

    @NotNull
    public List<KanbanBoard> findByFilter(@NotNull final String projectSlug,
            @NotNull final PageRequestDTO requestParams) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<KanbanBoard> cq = cb.createQuery(KanbanBoard.class);
        final Root<KanbanBoard> root = cq.from(KanbanBoard.class);

        final Set<Predicate> predicates = createPredicates(cb, root, projectSlug);

        cq.select(root).where(predicates.toArray(Predicate[]::new))
                .orderBy(createOrderByClauses(cb, root, requestParams));

        final TypedQuery<KanbanBoard> query = entityManager.createQuery(cq);
        query.setFirstResult(requestParams.getSkip().intValue());
        if (requestParams.getTop().intValue() > 0) {
            query.setMaxResults(requestParams.getTop().intValue());
        }
        return query.getResultList();
    }

    @NotNull
    public Long countByFilter(@NotNull final String projectSlug) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        final CriteriaQuery<Long> query = cb.createQuery(Long.class);
        final Root<KanbanBoard> root = query.from(KanbanBoard.class);

        final Set<Predicate> predicates = createPredicates(cb, root, projectSlug);

        query.select(cb.count(root)).where(predicates.toArray(Predicate[]::new));

        return entityManager.createQuery(query).getSingleResult();
    }

    private Set<Predicate> createPredicates(final CriteriaBuilder cb,
            final Root<KanbanBoard> root, final String projectSlug) {
        final Set<Predicate> predicates = new HashSet<>();
        predicates.add(cb.equal(root.get(KanbanBoard_.PROJECT).get(Project_.SLUG), projectSlug));
        predicates.add(cb.equal(root.get(KanbanBoard_.DELETED), Boolean.FALSE));
        return predicates;
    }

    private List<Order> createOrderByClauses(final CriteriaBuilder cb,
            final Root<KanbanBoard> root, final PageRequestDTO requestParams) {
        final Order defaultOrder = cb.asc(root.get(KanbanBoard_.CREATED));

        if (requestParams.getSort() == null || requestParams.getSort().isEmpty()) {
            return List.of(defaultOrder);
        }

        return requestParams.getSort()
                .stream()
                .map(sortParams -> sortParams.getOrder() == SortOrder.DESC
                                   ? cb.desc(root.get(sortParams.getField()))
                                   : cb.asc(root.get(sortParams.getField()))
                )
                .toList();
    }
}
