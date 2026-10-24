package com.cycrilabs.vuestra.projects.core.sprints.boundary;

import java.text.MessageFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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

import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintState;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintsRequestDTO;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.sprints.entity.Sprint;
import com.cycrilabs.vuestra.projects.core.sprints.entity.Sprint_;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class SprintsRepository {
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("projects")
    EntityManager entityManager;

    public void persistSprint(@NotNull final Sprint entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.persist(entity);
        }
    }

    public void deleteSprint(@NotNull final Sprint entity) {
        entityManager.remove(entity);
    }

    @NotNull
    public Sprint findOne(@NotNull final Project project, @NotNull final UUID sprintId)
            throws DataNotFoundException {
        final Sprint entity = entityManager.find(Sprint.class, sprintId);
        if (entity == null || !project.getId().equals(entity.getProjectId())) {
            throw new DataNotFoundException(MessageFormat.format(
                    "Sprint \"{0}\" not found in project \"{1}\".", sprintId, project.getSlug()));
        }
        return entity;
    }

    /**
     * Find the active sprint of the project.
     */
    @NotNull
    public Optional<Sprint> findActive(@NotNull final Project project) {
        return entityManager.createQuery("SELECT s FROM Sprint s"
                        + " WHERE s.projectId = :projectId AND s.state = :state", Sprint.class)
                .setParameter("projectId", project.getId())
                .setParameter("state", SprintState.ACTIVE)
                .getResultStream()
                .findFirst();
    }

    @NotNull
    public List<Sprint> findByFilter(@NotNull final Project project,
            @NotNull final SprintsRequestDTO requestParams) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Sprint> cq = cb.createQuery(Sprint.class);
        final Root<Sprint> root = cq.from(Sprint.class);

        final Set<Predicate> predicates = createPredicates(cb, root, project, requestParams);

        cq.select(root).where(predicates.toArray(Predicate[]::new))
                .orderBy(createOrderByClauses(cb, root, requestParams));

        final TypedQuery<Sprint> query = entityManager.createQuery(cq);
        query.setFirstResult(requestParams.getSkip().intValue());
        if (requestParams.getTop().intValue() > 0) {
            query.setMaxResults(requestParams.getTop().intValue());
        }
        return query.getResultList();
    }

    @NotNull
    public Long countByFilter(@NotNull final Project project,
            @NotNull final SprintsRequestDTO requestParams) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> query = cb.createQuery(Long.class);
        final Root<Sprint> root = query.from(Sprint.class);

        final Set<Predicate> predicates = createPredicates(cb, root, project, requestParams);

        query.select(cb.count(root)).where(predicates.toArray(Predicate[]::new));

        return entityManager.createQuery(query).getSingleResult();
    }

    private Set<Predicate> createPredicates(final CriteriaBuilder cb, final Root<Sprint> root,
            final Project project, final SprintsRequestDTO requestParams) {
        final Set<Predicate> predicates = new HashSet<>();
        predicates.add(cb.equal(root.get(Sprint_.projectId), project.getId()));
        if (Objects.nonNull(requestParams.getStates()) && !requestParams.getStates().isEmpty()) {
            predicates.add(root.get(Sprint_.state).in(requestParams.getStates()));
        }
        return predicates;
    }

    /**
     * Sprints are ordered by their start date by default, sprints without start date last, and
     * then in the order they were created.
     */
    private List<Order> createOrderByClauses(final CriteriaBuilder cb, final Root<Sprint> root,
            final SprintsRequestDTO requestParams) {
        if (requestParams.getSort() == null || requestParams.getSort().isEmpty()) {
            return List.of(cb.asc(root.get(Sprint_.startDate)),
                    cb.asc(root.get(Sprint_.created)));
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
