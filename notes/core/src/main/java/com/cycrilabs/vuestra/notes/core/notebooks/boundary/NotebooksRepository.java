package com.cycrilabs.vuestra.notes.core.notebooks.boundary;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notes.core.notebooks.entity.Notebook;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class NotebooksRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("notes")
    EntityManager entityManager;

    public void persist(final Notebook entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public void remove(final Notebook entity) {
        entityManager.remove(entity);
    }

    /**
     * Finds a notebook visible to the given user. Notebooks are private to their creator.
     *
     * @param id the ID of the notebook
     * @param user the current user, {@code null} disables the ownership check
     * @return the notebook
     * @throws DataNotFoundException if the notebook does not exist or belongs to another user
     */
    public Notebook findById(final UUID id, final String user) throws DataNotFoundException {
        final Notebook entity = entityManager.find(Notebook.class, id);
        if (entity == null || !isVisible(entity, user)) {
            final String message =
                    MessageFormat.format("No notebook with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    /**
     * Finds all notebooks of the given user ordered by order index and name.
     */
    public List<Notebook> findAll(final String user) {
        final String ownership = user == null
                                 ? ""
                                 : " WHERE (n.creator IS NULL OR n.creator = :user)";
        final var query = entityManager.createQuery(
                "SELECT n FROM Notebook n" + ownership + " ORDER BY n.orderIndex, n.name, n.id",
                Notebook.class);
        if (user != null) {
            query.setParameter("user", user);
        }
        return query.getResultList();
    }

    /**
     * Moves all children of the given notebook to the given new parent.
     */
    public void moveChildren(final UUID parentId, final UUID newParentId) {
        entityManager.createQuery("UPDATE Notebook n SET n.parentId = :newParentId"
                        + " WHERE n.parentId = :parentId")
                .setParameter("newParentId", newParentId)
                .setParameter("parentId", parentId)
                .executeUpdate();
    }

    private boolean isVisible(final Notebook entity, final String user) {
        return user == null || entity.getCreator() == null || user.equals(entity.getCreator());
    }
}
