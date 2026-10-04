package com.cycrilabs.vuestra.accounting.core.rules.boundary;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleResourceType;
import com.cycrilabs.vuestra.accounting.core.rules.entity.Rule;
import com.cycrilabs.vuestra.accounting.core.rules.entity.RuleApplication;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class RulesRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public void persist(final Rule entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entity.getConditions().forEach(c -> c.setCreator(authenticatedUser.getCreator()));
        entity.getActions().forEach(a -> a.setCreator(authenticatedUser.getCreator()));
        entityManager.persist(entity);
    }

    public void remove(final Rule entity) {
        entityManager.createNamedQuery(RuleApplication.DETACH_RULE)
                .setParameter("ruleId", entity.getId())
                .executeUpdate();
        entityManager.remove(entity);
    }

    /**
     * Writes pending changes, e.g. after replacing the conditions of a rule.
     */
    public void flush() {
        entityManager.flush();
    }

    public Rule findById(final UUID id) throws DataNotFoundException {
        final Rule entity = entityManager.find(Rule.class, id);
        if (entity == null) {
            throw new DataNotFoundException(
                    MessageFormat.format("No rule with given ID \"{0}\" found", id));
        }
        return entity;
    }

    public List<Rule> findAll() {
        return entityManager.createNamedQuery(Rule.FIND_ALL, Rule.class).getResultList();
    }

    public List<Rule> findActive(final RuleResourceType resourceType) {
        return entityManager.createNamedQuery(Rule.FIND_ACTIVE, Rule.class)
                .setParameter("resourceType", resourceType)
                .getResultList();
    }

    public void persist(final RuleApplication application) {
        application.setCreator(authenticatedUser.getCreator());
        entityManager.persist(application);
    }

    public boolean exists(final Class<?> type, final UUID id) {
        return entityManager.find(type, id) != null;
    }

    public <T> T getReference(final Class<T> type, final UUID id) {
        return entityManager.getReference(type, id);
    }
}
