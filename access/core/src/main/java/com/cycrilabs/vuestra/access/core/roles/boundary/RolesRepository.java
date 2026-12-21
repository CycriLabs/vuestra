package com.cycrilabs.vuestra.access.core.roles.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import com.cycrilabs.vuestra.access.core.roles.entity.Role;

import io.quarkus.hibernate.orm.PersistenceUnit;

@ApplicationScoped
public class RolesRepository {
    @Inject
    @PersistenceUnit("access")
    EntityManager entityManager;

    /**
     * The roles that apply to the person: the roles for everybody and the roles assigned to
     * the person, with their permissions.
     */
    public List<Role> findEffective(final UUID personId) {
        return entityManager.createNamedQuery(Role.FIND_EFFECTIVE, Role.class)
                .setParameter(Role.PARAM_PERSON_ID, personId)
                .getResultList();
    }

    /**
     * Assigns the role with the code to the person, unless it is already assigned. Concurrent
     * first requests of the same person may both get here, so a duplicate is skipped by the
     * database instead of failing the transaction.
     */
    public void assignIfAbsent(final String roleCode, final UUID personId,
            final String creator) {
        entityManager.createNativeQuery("""
                        INSERT INTO {h-schema}role_assignment
                            (id, creator, created, updated, role_id, person_id)
                        SELECT gen_random_uuid(), :creator, now(), now(), r.id, :personId
                        FROM {h-schema}role r
                        WHERE r.code = :roleCode
                        ON CONFLICT (role_id, person_id) DO NOTHING
                        """)
                .setParameter("creator", creator)
                .setParameter("personId", personId)
                .setParameter("roleCode", roleCode)
                .executeUpdate();
    }
}
