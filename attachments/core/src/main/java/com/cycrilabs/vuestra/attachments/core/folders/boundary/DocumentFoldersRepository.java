package com.cycrilabs.vuestra.attachments.core.folders.boundary;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import com.cycrilabs.vuestra.attachments.core.folders.entity.DocumentFolder;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@ApplicationScoped
public class DocumentFoldersRepository {
    @Inject
    @PersistenceUnit("attachments")
    EntityManager entityManager;

    public void persist(final DocumentFolder entity) {
        entityManager.persist(entity);
    }

    public void remove(final DocumentFolder entity) {
        entityManager.remove(entity);
    }

    /**
     * @throws DataNotFoundException if the folder does not exist
     */
    public DocumentFolder findById(final UUID id) throws DataNotFoundException {
        final DocumentFolder entity = entityManager.find(DocumentFolder.class, id);
        if (entity == null) {
            throw new DataNotFoundException(
                    MessageFormat.format("No folder with given ID \"{0}\" found", id));
        }
        return entity;
    }

    /**
     * Finds all folders ordered by name.
     */
    public List<DocumentFolder> findAll() {
        return entityManager.createNamedQuery(DocumentFolder.FIND_ALL, DocumentFolder.class)
                .getResultList();
    }

    /**
     * Moves all children of the given folder to the given new parent.
     */
    public void moveChildren(final UUID parentId, final UUID newParentId) {
        entityManager.createNamedQuery(DocumentFolder.MOVE_CHILDREN)
                .setParameter("newParentId", newParentId)
                .setParameter("parentId", parentId)
                .executeUpdate();
    }
}
