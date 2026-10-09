package com.cycrilabs.vuestra.notes.core.notes.boundary;

import java.text.MessageFormat;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notes.api.notes.entity.NoteStatus;
import com.cycrilabs.vuestra.notes.core.notes.entity.Note;
import com.cycrilabs.vuestra.notes.core.notes.entity.Note_;
import com.cycrilabs.vuestra.notes.core.notes.entity.NotebookCount;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class NotesRepository {
    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("notes")
    EntityManager entityManager;

    public void persist(final Note entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public Stream<Note> findAll(final Integer top, final Integer skip) {
        return entityManager.createNamedQuery(Note.FIND_ALL, Note.class)
                .setParameter(Note.PARAM_EXCLUDED_STATUS, NoteStatus.DELETED)
                .setFirstResult(skip.intValue())
                .setMaxResults(top.intValue())
                .getResultStream();
    }

    public Long count() {
        return entityManager.createNamedQuery(Note.COUNT_ALL, Long.class)
                .setParameter(Note.PARAM_EXCLUDED_STATUS, NoteStatus.DELETED)
                .getSingleResult();
    }

    public Note findById(final UUID id) throws DataNotFoundException {
        // use find here to directly trigger the SQL request instead of getReference() for proxy
        // in contrast to getReference(), no EntityNotFoundException is thrown if the entity is
        // not found; instead, null is returned
        final Note entity = entityManager.find(Note.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No note with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    public Stream<Note> findAllForBusinessEntity(final String businessModule,
            final String businessType, final String businessIdentifier, final Integer top,
            final Integer skip) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Note> cq = cb.createQuery(Note.class);
        final Root<Note> root = cq.from(Note.class);

        final Set<Predicate> predicates = createPredicates(cb, root, businessModule, businessType,
                businessIdentifier);
        cq.select(root)
                .where(predicates.toArray(Predicate[]::new))
                .orderBy(cb.asc(root.get(Note_.ORDER_INDEX)), cb.asc(root.get(Note_.ID)));

        final TypedQuery<Note> query = entityManager.createQuery(cq);
        query.setFirstResult(skip.intValue());
        if (top.intValue() > 0) {
            query.setMaxResults(top.intValue());
        }
        return query.getResultStream();
    }

    public Long countForBusinessEntity(final String businessModule, final String businessType,
            final String businessIdentifier) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        final Root<Note> root = cq.from(Note.class);

        final Set<Predicate> predicates = createPredicates(cb, root, businessModule, businessType,
                businessIdentifier);
        cq.select(cb.count(root)).where(predicates.toArray(Predicate[]::new));

        return entityManager.createQuery(cq).getSingleResult();
    }

    /**
     * Removes the given notebook from all notes, i.e. moves the notes to the inbox.
     */
    public void clearNotebook(final UUID notebookId) {
        entityManager.createQuery(
                        "UPDATE Note n SET n.notebookId = NULL WHERE n.notebookId = :notebookId")
                .setParameter("notebookId", notebookId)
                .executeUpdate();
    }

    /**
     * Counts the active notes per notebook.
     *
     * @return the count of notes by notebook ID
     */
    public Map<UUID, Long> countByNotebook(final Collection<UUID> notebookIds) {
        if (notebookIds.isEmpty()) {
            return Map.of();
        }
        return entityManager.createQuery("""
                        SELECT new com.cycrilabs.vuestra.notes.core.notes.entity.NotebookCount(
                            n.notebookId, COUNT(n))
                        FROM Note n
                        WHERE n.notebookId IN :notebookIds AND n.status = :active
                        GROUP BY n.notebookId
                        """, NotebookCount.class)
                .setParameter("notebookIds", notebookIds)
                .setParameter("active", NoteStatus.ACTIVE)
                .getResultStream()
                .collect(Collectors.toMap(NotebookCount::notebookId, NotebookCount::count));
    }

    private Set<Predicate> createPredicates(final CriteriaBuilder cb, final Root<Note> root,
            final String businessModule, final String businessType,
            final String businessIdentifier) {
        final Set<Predicate> predicates = new HashSet<>();
        predicates.add(cb.notEqual(root.get(Note_.STATUS), NoteStatus.DELETED));
        if (Objects.nonNull(businessModule)) {
            predicates.add(cb.equal(root.get(Note_.BUSINESS_MODULE), businessModule));
        }
        if (Objects.nonNull(businessType)) {
            predicates.add(cb.equal(root.get(Note_.BUSINESS_TYPE), businessType));
        }
        if (Objects.nonNull(businessIdentifier)) {
            predicates.add(cb.equal(root.get(Note_.BUSINESS_IDENTIFIER), businessIdentifier));
        }

        return predicates;
    }
}
