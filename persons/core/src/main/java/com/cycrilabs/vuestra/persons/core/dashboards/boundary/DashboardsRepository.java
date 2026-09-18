package com.cycrilabs.vuestra.persons.core.dashboards.boundary;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.core.dashboards.entity.Dashboard;
import com.cycrilabs.vuestra.persons.core.dashboards.entity.Dashboard_;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class DashboardsRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    @Transactional
    public void persist(final Dashboard entity) {
        entityManager.persist(entity);
        entityManager.flush();
    }

    @Transactional
    public void remove(final Dashboard entity) {
        entityManager.remove(entity);
        entityManager.flush();
    }

    public Dashboard readById(final UUID id) throws DataNotFoundException {
        final Dashboard entity = entityManager.find(Dashboard.class, id);
        if (entity == null || !entity.getCreator().equals(authenticatedUser.getCreator())) {
            final String message =
                    MessageFormat.format("No dashboard with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    public List<Dashboard> findByUser() {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Dashboard> cq = cb.createQuery(Dashboard.class);
        final Root<Dashboard> root = cq.from(Dashboard.class);

        cq.select(root)
                .where(cb.equal(root.get(Dashboard_.creator), authenticatedUser.getCreator()))
                .orderBy(cb.asc(root.get(Dashboard_.created)));

        final TypedQuery<Dashboard> query = entityManager.createQuery(cq);
        return query.getResultList();
    }
}

