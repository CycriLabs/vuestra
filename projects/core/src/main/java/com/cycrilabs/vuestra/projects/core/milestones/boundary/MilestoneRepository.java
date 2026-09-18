package com.cycrilabs.vuestra.projects.core.milestones.boundary;

import java.text.MessageFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestonesRequestDTO;
import com.cycrilabs.vuestra.projects.core.milestones.entity.Milestone;
import com.cycrilabs.vuestra.projects.core.milestones.entity.Milestone_;
import com.cycrilabs.vuestra.projects.core.projects.boundary.ProjectsRepository;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project_;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class MilestoneRepository {
    private final ProjectsRepository projectsRepository;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("projects")
    EntityManager entityManager;

    public void persistMilestone(final String projectSlug, final Milestone entity)
            throws DataNotFoundException, DuplicateEntityKeyException {
        final Project project = projectsRepository.findBySlug(projectSlug);
        final Milestone existingEntity = findExistingVersion(project.getId(), entity.getVersion());
        if (existingEntity != null) {
            throw new DuplicateEntityKeyException(
                    MessageFormat.format("Milestone \"{0}\" for project \"{1}\" already exists.",
                            entity.getVersion(), project.getTitle()));
        }

        if (!requestExecutionContext.isValidateOnly()) {
            project.addMilestone(entity);
        }
    }

    private Milestone findExistingVersion(final UUID projectId, final String version) {
        try {
            return entityManager.createNamedQuery(Milestone.FIND_EXISTING_VERSION, Milestone.class)
                    .setParameter(Milestone.COLUMN_VERSION, version)
                    .setParameter(Milestone.COLUMN_PROJECT_ID, projectId)
                    .getSingleResult();
        } catch (final NoResultException e) {
            return null;
        }
    }

    public Milestone findById(final UUID id) throws DataNotFoundException {
        final Milestone entity = entityManager.find(Milestone.class, id);
        if (entity == null || entity.isDeleted()) {
            final String message =
                    MessageFormat.format("No milestone with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    public List<Milestone> findByFilter(final String projectSlug,
            final MilestonesRequestDTO requestParams) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Milestone> cq = cb.createQuery(Milestone.class);
        final Root<Milestone> root = cq.from(Milestone.class);

        final Set<Predicate> predicates = createPredicates(cb, root, projectSlug, requestParams);

        cq.select(root).where(predicates.toArray(Predicate[]::new))
                .orderBy(createOrderByClauses(cb, root, requestParams));

        final TypedQuery<Milestone> query = entityManager.createQuery(cq);
        query.setFirstResult(requestParams.getSkip().intValue());
        if (requestParams.getTop().intValue() > 0) {
            query.setMaxResults(requestParams.getTop().intValue());
        }
        return query.getResultList();
    }

    public Long countByFilter(final String projectSlug,
            final MilestonesRequestDTO requestParams) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        final CriteriaQuery<Long> query = cb.createQuery(Long.class);
        final Root<Milestone> root = query.from(Milestone.class);

        final Set<Predicate> predicates = createPredicates(cb, root, projectSlug, requestParams);

        query.select(cb.count(root)).where(predicates.toArray(Predicate[]::new));

        return entityManager.createQuery(query).getSingleResult();
    }

    private Set<Predicate> createPredicates(final CriteriaBuilder cb, final Root<Milestone> root,
            final String projectSlug, final MilestonesRequestDTO requestParams) {
        final Set<Predicate> predicates = new HashSet<>();
        predicates.add(cb.equal(root.get(Milestone_.PROJECT).get(Project_.SLUG), projectSlug));
        predicates.add(cb.equal(root.get(Milestone_.DELETED), Boolean.FALSE));
        return predicates;
    }

    private List<Order> createOrderByClauses(final CriteriaBuilder cb, final Root<Milestone> root,
            final MilestonesRequestDTO requestParams) {
        final Order issueDateOrder = cb.desc(root.get(Milestone_.CREATED));

        if (Objects.isNull(requestParams.getSort()) || requestParams.getSort().isEmpty()) {
            return List.of(issueDateOrder);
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
