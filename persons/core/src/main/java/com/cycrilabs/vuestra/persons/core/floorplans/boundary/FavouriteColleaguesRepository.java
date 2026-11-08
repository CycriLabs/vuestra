package com.cycrilabs.vuestra.persons.core.floorplans.boundary;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.core.floorplans.entity.FavouriteColleague;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class FavouriteColleaguesRepository {
    private final AuthenticatedUser authenticatedUser;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    /**
     * The favourites of the person with their colleagues, ordered by name.
     */
    public List<FavouriteColleague> findByPerson(@NotNull final UUID personId) {
        return entityManager.createQuery("SELECT f FROM FavouriteColleague f "
                                + "JOIN FETCH f.colleague c WHERE f.person.id = :personId "
                                + "ORDER BY LOWER(c.lastName), LOWER(c.firstName), c.id",
                        FavouriteColleague.class)
                .setParameter("personId", personId)
                .getResultList();
    }

    public Set<UUID> findColleagueIds(@NotNull final UUID personId) {
        return entityManager.createQuery("SELECT f.colleague.id FROM FavouriteColleague f "
                        + "WHERE f.person.id = :personId", UUID.class)
                .setParameter("personId", personId)
                .getResultStream()
                .collect(Collectors.toSet());
    }

    public Optional<FavouriteColleague> find(@NotNull final UUID personId,
            @NotNull final UUID colleagueId) {
        return entityManager.createQuery("SELECT f FROM FavouriteColleague f "
                        + "WHERE f.person.id = :personId AND f.colleague.id = :colleagueId",
                        FavouriteColleague.class)
                .setParameter("personId", personId)
                .setParameter("colleagueId", colleagueId)
                .getResultStream()
                .findFirst();
    }

    @Transactional
    public void persist(@NotNull final FavouriteColleague entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entity.setCreator(authenticatedUser.getCreator());
            entityManager.persist(entity);
            entityManager.flush();
        }
    }

    @Transactional
    public void delete(@NotNull final FavouriteColleague entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.remove(entity);
            entityManager.flush();
        }
    }
}
