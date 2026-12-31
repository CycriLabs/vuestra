package com.cycrilabs.vuestra.agentsessions.core.files.boundary;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import io.quarkus.hibernate.orm.PersistenceUnit;

import com.cycrilabs.vuestra.agentsessions.core.files.entity.AgentSessionFile;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequestScoped
public class AgentSessionFilesRepository {
    @Inject
    @PersistenceUnit("agent-sessions")
    EntityManager entityManager;

    public List<AgentSessionFile> findBySession(final UUID sessionId) {
        return entityManager.createQuery("""
                        SELECT f FROM AgentSessionFile f
                        WHERE f.session.id = :sessionId
                        ORDER BY f.name""", AgentSessionFile.class)
                .setParameter("sessionId", sessionId)
                .getResultList();
    }

    /**
     * Find a file of the session; files of other sessions are not found.
     */
    public AgentSessionFile find(final UUID sessionId, final UUID id)
            throws DataNotFoundException {
        return entityManager.createQuery("""
                        SELECT f FROM AgentSessionFile f
                        WHERE f.id = :id AND f.session.id = :sessionId""",
                        AgentSessionFile.class)
                .setParameter("id", id)
                .setParameter("sessionId", sessionId)
                .getResultStream()
                .findFirst()
                .orElseThrow(() -> new DataNotFoundException(MessageFormat.format(
                        "{0} \"{1}\" not found.", AgentSessionFile.NAME, id)));
    }

    /**
     * Delete the files of the session; a trigger removes their large objects.
     */
    public void deleteBySession(final UUID sessionId) {
        entityManager.createQuery(
                        "DELETE FROM AgentSessionFile f WHERE f.session.id = :sessionId")
                .setParameter("sessionId", sessionId)
                .executeUpdate();
    }

    /**
     * Store the file. Its content is copied before the method returns, so its stream can be closed
     * afterwards.
     */
    public void persist(final AgentSessionFile file) {
        entityManager.persist(file);
        entityManager.flush();
    }
}
