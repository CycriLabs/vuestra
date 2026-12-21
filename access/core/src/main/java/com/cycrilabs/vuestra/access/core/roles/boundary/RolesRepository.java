package com.cycrilabs.vuestra.access.core.roles.boundary;

import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import com.cycrilabs.vuestra.access.core.roles.entity.Role;
import com.cycrilabs.vuestra.access.core.roles.entity.RoleAssignment;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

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
     * All roles with their permissions: system roles first, then by name.
     */
    public List<Role> findAll() {
        return entityManager.createQuery("""
                        SELECT DISTINCT r FROM Role r LEFT JOIN FETCH r.permissions
                        ORDER BY r.system DESC, r.name""", Role.class)
                .getResultList();
    }

    public Role findById(final UUID id) throws DataNotFoundException {
        final Role role = entityManager.find(Role.class, id);
        if (role == null) {
            throw new DataNotFoundException(
                    MessageFormat.format("Role with ID \"{0}\" not found.", id));
        }
        return role;
    }

    /**
     * Whether a role other than the given one ({@code null} for none) has the code or, ignoring
     * case, the name.
     */
    public boolean existsOther(final UUID exceptId, final String code, final String name) {
        return entityManager.createQuery("""
                        SELECT r.id FROM Role r
                        WHERE r.code = :code OR LOWER(r.name) = LOWER(:name)""", UUID.class)
                .setParameter("code", code)
                .setParameter("name", name)
                .getResultStream()
                .anyMatch(id -> !id.equals(exceptId));
    }

    /**
     * Number of assignments per role ID; roles without assignments are missing.
     */
    public Map<UUID, Long> countAssignmentsByRole() {
        return entityManager.createQuery("""
                        SELECT a.role.id, COUNT(a) FROM RoleAssignment a
                        GROUP BY a.role.id""", Object[].class)
                .getResultStream()
                .collect(Collectors.toMap(row -> (UUID) row[0], row -> (Long) row[1]));
    }

    public long countAssignments(final Role role) {
        return entityManager.createQuery(
                        "SELECT COUNT(a) FROM RoleAssignment a WHERE a.role = :role", Long.class)
                .setParameter("role", role)
                .getSingleResult();
    }

    /**
     * The assignments of the role, oldest first.
     */
    public List<RoleAssignment> findAssignments(final Role role) {
        return entityManager.createQuery("""
                        SELECT a FROM RoleAssignment a WHERE a.role = :role
                        ORDER BY a.created, a.id""", RoleAssignment.class)
                .setParameter("role", role)
                .getResultList();
    }

    public Optional<RoleAssignment> findAssignment(final Role role, final UUID personId) {
        return entityManager.createQuery("""
                        SELECT a FROM RoleAssignment a
                        WHERE a.role = :role AND a.personId = :personId""", RoleAssignment.class)
                .setParameter("role", role)
                .setParameter("personId", personId)
                .getResultStream()
                .findFirst();
    }

    public void persist(final Object entity) {
        entityManager.persist(entity);
        entityManager.flush();
    }

    public void remove(final RoleAssignment assignment) {
        entityManager.remove(assignment);
    }

    /**
     * Deletes the role with its permissions and assignments.
     */
    public void remove(final Role role) {
        entityManager.createQuery("DELETE FROM RoleAssignment a WHERE a.role = :role")
                .setParameter("role", role)
                .executeUpdate();
        entityManager.remove(role);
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
