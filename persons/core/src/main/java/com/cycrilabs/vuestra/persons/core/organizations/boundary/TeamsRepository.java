package com.cycrilabs.vuestra.persons.core.organizations.boundary;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import io.quarkus.hibernate.orm.PersistenceUnit;

import com.cycrilabs.vuestra.persons.api.organizations.entity.TeamRefDTO;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Team;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

/**
 * Teams of organizations. Writes are skipped in validate only mode.
 */
@RequiredArgsConstructor
@RequestScoped
public class TeamsRepository {
    private final AuthenticatedUser authenticatedUser;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    public void persist(@NotNull final Team entity) {
        entity.setCreator(authenticatedUser.getEmail());
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.persist(entity);
            entityManager.flush();
        }
    }

    public void remove(@NotNull final Team entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.remove(entity);
        }
    }

    /**
     * Find a team of the given organization.
     */
    @NotNull
    public Team findOne(@NotNull final UUID organizationId, @NotNull final UUID teamId)
            throws DataNotFoundException {
        final Team entity = entityManager.find(Team.class, teamId);
        if (entity == null || !organizationId.equals(entity.getOrganization().getId())) {
            throw new DataNotFoundException(MessageFormat.format(
                    "Team \"{0}\" not found in organization \"{1}\".", teamId, organizationId));
        }
        return entity;
    }

    /**
     * The teams of an organization, ordered by name.
     */
    @NotNull
    public List<Team> findByOrganization(@NotNull final UUID organizationId) {
        return entityManager.createQuery("""
                        SELECT t FROM Team t
                        WHERE t.organization.id = :organizationId
                        ORDER BY LOWER(t.name), t.id""", Team.class)
                .setParameter("organizationId", organizationId)
                .getResultList();
    }

    /**
     * The number of members of each of the given teams; teams without members are missing.
     */
    @NotNull
    public Map<UUID, Long> countMembers(@NotNull final Collection<UUID> teamIds) {
        if (teamIds.isEmpty()) {
            return Map.of();
        }
        return entityManager.createQuery("""
                        SELECT t.id, COUNT(m) FROM Team t JOIN t.members m
                        WHERE t.id IN :teamIds
                        GROUP BY t.id""", Object[].class)
                .setParameter("teamIds", teamIds)
                .getResultStream()
                .collect(Collectors.toMap(row -> (UUID) row[0], row -> (Long) row[1]));
    }

    /**
     * Whether another team of the organization has the name, ignoring case.
     */
    public boolean existsByName(@NotNull final UUID organizationId, @NotNull final String name,
            final UUID excludedTeamId) {
        return !entityManager.createQuery("""
                        SELECT t.id FROM Team t
                        WHERE t.organization.id = :organizationId
                          AND LOWER(t.name) = LOWER(:name)""", UUID.class)
                .setParameter("organizationId", organizationId)
                .setParameter("name", name)
                .getResultStream()
                .filter(id -> !id.equals(excludedTeamId))
                .toList()
                .isEmpty();
    }

    /**
     * The teams of each of the given employments, ordered by name; employments without team are
     * missing.
     */
    @NotNull
    public Map<UUID, List<TeamRefDTO>> findRefsByEmployments(
            @NotNull final Collection<UUID> employmentIds) {
        if (employmentIds.isEmpty()) {
            return Map.of();
        }
        return entityManager.createQuery("""
                        SELECT m.id, t.id, t.name FROM Team t JOIN t.members m
                        WHERE m.id IN :employmentIds
                        ORDER BY LOWER(t.name), t.id""", Object[].class)
                .setParameter("employmentIds", employmentIds)
                .getResultStream()
                .collect(Collectors.groupingBy(row -> (UUID) row[0], LinkedHashMap::new,
                        Collectors.mapping(row -> new TeamRefDTO((UUID) row[1], (String) row[2]),
                                Collectors.toList())));
    }

    /**
     * The IDs of the teams the person belongs to through an employment by the organization.
     */
    @NotNull
    public List<UUID> findTeamIdsOfPerson(@NotNull final UUID organizationId,
            @NotNull final UUID personId) {
        return entityManager.createQuery("""
                        SELECT t.id FROM Team t JOIN t.members m
                        WHERE t.organization.id = :organizationId AND m.person.id = :personId""",
                        UUID.class)
                .setParameter("organizationId", organizationId)
                .setParameter("personId", personId)
                .getResultList();
    }

    /**
     * Where a team restricts floor plans or desks.
     *
     * @param source
     *         {@code floorPlans[<id>]} or {@code desks[<id>]}
     * @param label
     *         the floor plan name, or the floor plan name and the desk number
     */
    public record TeamUse(String source, String label) {
    }

    /**
     * The floor plans and desks restricted to the team, ordered by floor plan and desk number.
     */
    @NotNull
    public List<TeamUse> findUses(@NotNull final UUID teamId) {
        final List<TeamUse> uses = new ArrayList<>();
        entityManager.createQuery("""
                        SELECT f.id, f.name FROM FloorPlan f JOIN f.teams t
                        WHERE t.id = :teamId
                        ORDER BY LOWER(f.name), f.id""", Object[].class)
                .setParameter("teamId", teamId)
                .getResultStream()
                .map(row -> new TeamUse("floorPlans[" + row[0] + "]", (String) row[1]))
                .forEach(uses::add);
        entityManager.createQuery("""
                        SELECT d.id, f.name, d.deskNumber FROM Desk d JOIN d.floorPlan f
                        JOIN d.teams t
                        WHERE t.id = :teamId
                        ORDER BY LOWER(f.name), f.id, d.deskNumber""", Object[].class)
                .setParameter("teamId", teamId)
                .getResultStream()
                .map(row -> new TeamUse("desks[" + row[0] + "]", row[1] + " / " + row[2]))
                .forEach(uses::add);
        return uses;
    }
}
