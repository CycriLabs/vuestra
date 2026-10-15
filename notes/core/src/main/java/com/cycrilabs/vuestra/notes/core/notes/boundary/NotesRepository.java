package com.cycrilabs.vuestra.notes.core.notes.boundary;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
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
import jakarta.persistence.criteria.AbstractQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notes.api.notes.entity.NoteStatus;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionKind;
import com.cycrilabs.vuestra.notes.api.notes.entity.NotesFilterRequestDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.TagDTO;
import com.cycrilabs.vuestra.notes.core.notes.control.SearchTerms;
import com.cycrilabs.vuestra.notes.core.notes.control.TagNormalizer;
import com.cycrilabs.vuestra.notes.core.notes.entity.Note;
import com.cycrilabs.vuestra.notes.core.notes.entity.NoteVersion;
import com.cycrilabs.vuestra.notes.core.notes.entity.NoteVersion_;
import com.cycrilabs.vuestra.notes.core.notes.entity.NoteVisit;
import com.cycrilabs.vuestra.notes.core.notes.entity.Note_;
import com.cycrilabs.vuestra.notes.core.notes.entity.NotebookCount;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@ApplicationScoped
public class NotesRepository {
    /**
     * Fields the note summaries can be sorted by.
     */
    private static final Set<String> SORTABLE_FIELDS =
            Set.of(Note_.NAME, Note_.CREATED, Note_.UPDATED);

    private final AuthenticatedUser authenticatedUser;

    @Inject
    @PersistenceUnit("notes")
    EntityManager entityManager;

    public void persist(final Note entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public void persist(final NoteVersion entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    public void persist(final NoteVisit entity) {
        entity.setCreator(authenticatedUser.getCreator());
        entityManager.persist(entity);
    }

    /**
     * Synchronizes the persistence context with the database, e.g. before bulk operations.
     */
    public void flush() {
        entityManager.flush();
    }

    /**
     * Finds the notes that are visible to the given user and not deleted.
     *
     * @param user the current user, {@code null} only sees shared notes
     */
    public Stream<Note> findAll(final String user, final Integer top, final Integer skip) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Note> cq = cb.createQuery(Note.class);
        final Root<Note> root = cq.from(Note.class);

        cq.select(root)
                .where(createAllPredicates(cb, root, user).toArray(Predicate[]::new))
                .orderBy(cb.asc(root.get(Note_.ORDER_INDEX)), cb.asc(root.get(Note_.ID)));
        return entityManager.createQuery(cq)
                .setFirstResult(skip.intValue())
                .setMaxResults(top.intValue())
                .getResultStream();
    }

    public Long count(final String user) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        final Root<Note> root = cq.from(Note.class);

        cq.select(cb.count(root))
                .where(createAllPredicates(cb, root, user).toArray(Predicate[]::new));
        return entityManager.createQuery(cq).getSingleResult();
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
     * Finds the notes matching the given filter that are visible to the given user.
     *
     * @param filter the filter including paging and sorting
     * @param searchWords the lower-cased search words
     * @param user the current user, {@code null} disables the ownership check
     * @param now the current time used to exclude expired notes
     * @return the matching notes
     */
    public List<Note> findSummaries(final NotesFilterRequestDTO filter,
            final List<String> searchWords, final String user, final LocalDateTime now) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Note> cq = cb.createQuery(Note.class);
        final Root<Note> root = cq.from(Note.class);

        final List<Predicate> predicates =
                createSummaryPredicates(cb, cq, root, filter, searchWords, user, now);
        cq.select(root)
                .where(predicates.toArray(Predicate[]::new))
                .orderBy(createSummaryOrder(cb, root, filter.getSort()));

        final TypedQuery<Note> query = entityManager.createQuery(cq);
        query.setFirstResult(valueOrDefault(filter.getSkip(), 0));
        final int top = valueOrDefault(filter.getTop(), 100);
        if (top > 0) {
            query.setMaxResults(top);
        }
        return query.getResultList();
    }

    public Long countSummaries(final NotesFilterRequestDTO filter, final List<String> searchWords,
            final String user, final LocalDateTime now) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        final Root<Note> root = cq.from(Note.class);

        final List<Predicate> predicates =
                createSummaryPredicates(cb, cq, root, filter, searchWords, user, now);
        cq.select(cb.count(root)).where(predicates.toArray(Predicate[]::new));

        return entityManager.createQuery(cq).getSingleResult();
    }

    /**
     * Finds the notes linking to the given note that are visible to the given user and not
     * deleted.
     */
    public List<Note> findBacklinks(final UUID target, final String user,
            final LocalDateTime now) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Note> cq = cb.createQuery(Note.class);
        final Root<Note> root = cq.from(Note.class);
        final Join<Note, UUID> links = root.join(Note_.linkedNoteIds);

        final List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(links, target));
        predicates.add(cb.notEqual(root.get(Note_.STATUS), NoteStatus.DELETED));
        predicates.add(createNotExpiredPredicate(cb, root, now));
        final Predicate visible = createVisiblePredicate(cb, root, user);
        if (visible != null) {
            predicates.add(visible);
        }
        cq.select(root)
                .distinct(true)
                .where(predicates.toArray(Predicate[]::new))
                .orderBy(cb.desc(root.get(Note_.UPDATED)), cb.asc(root.get(Note_.ID)));
        return entityManager.createQuery(cq).getResultList();
    }

    /**
     * Finds the notes visited by the given user, most recently visited first.
     */
    public List<Note> findRecent(final String user, final LocalDateTime now, final int top,
            final int skip) {
        final TypedQuery<Note> query = entityManager.createQuery("""
                SELECT n FROM NoteVisit v, Note n
                WHERE n.id = v.noteId AND v.creator = :user AND n.status <> :deleted
                  AND (n.status <> :active OR n.expiresAt IS NULL OR n.expiresAt >= :now)
                ORDER BY v.visited DESC, n.id
                """, Note.class)
                .setParameter("user", user)
                .setParameter("deleted", NoteStatus.DELETED)
                .setParameter("active", NoteStatus.ACTIVE)
                .setParameter("now", now)
                .setFirstResult(skip);
        if (top > 0) {
            query.setMaxResults(top);
        }
        return query.getResultList();
    }

    public Long countRecent(final String user, final LocalDateTime now) {
        return entityManager.createQuery("""
                        SELECT COUNT(n) FROM NoteVisit v, Note n
                        WHERE n.id = v.noteId AND v.creator = :user AND n.status <> :deleted
                          AND (n.status <> :active OR n.expiresAt IS NULL OR n.expiresAt >= :now)
                        """, Long.class)
                .setParameter("user", user)
                .setParameter("deleted", NoteStatus.DELETED)
                .setParameter("active", NoteStatus.ACTIVE)
                .setParameter("now", now)
                .getSingleResult();
    }

    /**
     * Counts the tags of the active, non-expired standalone notes of the given user.
     *
     * @return the tags, most used first, then by name
     */
    public List<TagDTO> findTags(final String user, final LocalDateTime now) {
        final String ownership = user == null
                                 ? ""
                                 : " AND (n.creator IS NULL OR n.creator = :user)";
        final TypedQuery<TagDTO> query = entityManager.createQuery("""
                SELECT new com.cycrilabs.vuestra.notes.api.notes.entity.TagDTO(t, COUNT(n))
                FROM Note n JOIN n.tags t
                WHERE n.status = :active AND n.businessModule IS NULL
                  AND (n.expiresAt IS NULL OR n.expiresAt >= :now)
                """ + ownership + """
                 GROUP BY t
                 ORDER BY COUNT(n) DESC, t ASC
                """, TagDTO.class)
                .setParameter("active", NoteStatus.ACTIVE)
                .setParameter("now", now);
        if (user != null) {
            query.setParameter("user", user);
        }
        return query.getResultList();
    }

    /**
     * Finds the visit of the given user on the given note, if any.
     */
    public NoteVisit findVisit(final UUID noteId, final String user) {
        return entityManager.createQuery(
                        "SELECT v FROM NoteVisit v WHERE v.noteId = :noteId AND v.creator = :user",
                        NoteVisit.class)
                .setParameter("noteId", noteId)
                .setParameter("user", user)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    /**
     * Finds the last visits of the given user on the given notes.
     *
     * @return the time of the last visit by note ID
     */
    public Map<UUID, LocalDateTime> findVisits(final String user, final Collection<UUID> noteIds) {
        if (user == null || noteIds.isEmpty()) {
            return Map.of();
        }
        return entityManager.createQuery("""
                        SELECT v FROM NoteVisit v
                        WHERE v.creator = :user AND v.noteId IN :noteIds
                        """, NoteVisit.class)
                .setParameter("user", user)
                .setParameter("noteIds", noteIds)
                .getResultStream()
                .collect(Collectors.toMap(NoteVisit::getNoteId, NoteVisit::getVisited));
    }

    public List<NoteVersion> findVersions(final UUID noteId) {
        return entityManager.createQuery("""
                        SELECT v FROM NoteVersion v WHERE v.noteId = :noteId
                        ORDER BY v.created DESC, v.id
                        """, NoteVersion.class)
                .setParameter("noteId", noteId)
                .getResultList();
    }

    public NoteVersion findVersion(final UUID noteId, final UUID versionId)
            throws DataNotFoundException {
        final NoteVersion version = entityManager.find(NoteVersion.class, versionId);
        if (version == null || !version.getNoteId().equals(noteId)) {
            final String message = MessageFormat.format(
                    "No version with given ID \"{0}\" found for note \"{1}\"", versionId, noteId);
            throw new DataNotFoundException(message);
        }
        return version;
    }

    /**
     * Returns the creation time of the latest version of the given note.
     *
     * @return the creation time or {@code null} if the note has no versions
     */
    public LocalDateTime findLatestVersionCreated(final UUID noteId) {
        return entityManager.createQuery(
                        "SELECT MAX(v.created) FROM NoteVersion v WHERE v.noteId = :noteId",
                        LocalDateTime.class)
                .setParameter("noteId", noteId)
                .getSingleResult();
    }

    /**
     * Deletes the oldest automatic versions of the given note so that at most the given number
     * of automatic versions remain.
     */
    public void pruneAutoVersions(final UUID noteId, final int keep) {
        final List<UUID> obsolete = entityManager.createQuery("""
                        SELECT v.id FROM NoteVersion v
                        WHERE v.noteId = :noteId AND v.kind = :kind
                        ORDER BY v.created DESC, v.id
                        """, UUID.class)
                .setParameter("noteId", noteId)
                .setParameter("kind", NoteVersionKind.AUTO)
                .setFirstResult(keep)
                .getResultList();
        if (obsolete.isEmpty()) {
            return;
        }
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final var delete = cb.createCriteriaDelete(NoteVersion.class);
        final Root<NoteVersion> root = delete.from(NoteVersion.class);
        delete.where(root.get(NoteVersion_.ID).in(obsolete));
        entityManager.createQuery(delete).executeUpdate();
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
     * Counts the active, non-expired notes per notebook.
     *
     * @return the count of notes by notebook ID
     */
    public Map<UUID, Long> countByNotebook(final Collection<UUID> notebookIds,
            final LocalDateTime now) {
        if (notebookIds.isEmpty()) {
            return Map.of();
        }
        return entityManager.createQuery("""
                        SELECT new com.cycrilabs.vuestra.notes.core.notes.entity.NotebookCount(
                            n.notebookId, COUNT(n))
                        FROM Note n
                        WHERE n.notebookId IN :notebookIds AND n.status = :active
                          AND (n.expiresAt IS NULL OR n.expiresAt >= :now)
                        GROUP BY n.notebookId
                        """, NotebookCount.class)
                .setParameter("notebookIds", notebookIds)
                .setParameter("active", NoteStatus.ACTIVE)
                .setParameter("now", now)
                .getResultStream()
                .collect(Collectors.toMap(NotebookCount::notebookId, NotebookCount::count));
    }

    private List<Predicate> createAllPredicates(final CriteriaBuilder cb, final Root<Note> root,
            final String user) {
        final List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.notEqual(root.get(Note_.STATUS), NoteStatus.DELETED));
        predicates.add(user == null
                       ? cb.or(cb.isNotNull(root.get(Note_.BUSINESS_MODULE)),
                               cb.isNull(root.get(Note_.CREATOR)))
                       : createVisiblePredicate(cb, root, user));
        return predicates;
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

    private List<Predicate> createSummaryPredicates(final CriteriaBuilder cb,
            final AbstractQuery<?> cq, final Root<Note> root, final NotesFilterRequestDTO filter,
            final List<String> searchWords, final String user, final LocalDateTime now) {
        final List<Predicate> predicates = new ArrayList<>();
        final NoteStatus status = Objects.requireNonNullElse(filter.getStatus(),
                NoteStatus.ACTIVE);
        predicates.add(cb.equal(root.get(Note_.STATUS), status));
        predicates.add(createNotExpiredPredicate(cb, root, now));

        if (!Boolean.FALSE.equals(filter.getStandalone())) {
            predicates.add(cb.isNull(root.get(Note_.BUSINESS_MODULE)));
        }
        final Predicate visible = createVisiblePredicate(cb, root, user);
        if (visible != null) {
            predicates.add(visible);
        }

        if (Boolean.TRUE.equals(filter.getInbox())) {
            predicates.add(cb.isNull(root.get(Note_.NOTEBOOK_ID)));
        } else if (filter.getNotebookId() != null) {
            predicates.add(cb.equal(root.get(Note_.NOTEBOOK_ID), filter.getNotebookId()));
        }
        final String tag = TagNormalizer.normalize(filter.getTag());
        if (tag != null) {
            predicates.add(cb.isMember(tag, root.get(Note_.tags)));
        }
        if (filter.getType() != null) {
            predicates.add(cb.equal(root.get(Note_.TYPE), filter.getType()));
        }
        if (filter.getPinned() != null) {
            predicates.add(cb.equal(root.get(Note_.PINNED), filter.getPinned()));
        }
        if (Boolean.TRUE.equals(filter.getScratch())) {
            predicates.add(cb.isNotNull(root.get(Note_.EXPIRES_AT)));
        } else if (Boolean.FALSE.equals(filter.getScratch())) {
            predicates.add(cb.isNull(root.get(Note_.EXPIRES_AT)));
        }

        for (final String word : searchWords) {
            final String pattern = SearchTerms.containsPattern(word);
            final Subquery<Integer> tagQuery = cq.subquery(Integer.class);
            final Root<Note> tagRoot = tagQuery.correlate(root);
            final Join<Note, String> tags = tagRoot.join(Note_.tags);
            tagQuery.select(cb.literal(1))
                    .where(cb.like(tags, pattern, SearchTerms.ESCAPE));

            predicates.add(cb.or(
                    cb.like(cb.lower(root.get(Note_.name)), pattern, SearchTerms.ESCAPE),
                    cb.like(cb.lower(root.get(Note_.plainText)), pattern, SearchTerms.ESCAPE),
                    cb.exists(tagQuery)));
        }
        return predicates;
    }

    /**
     * Active notes whose expiry has passed are treated as deleted until the expiry job has moved
     * them to the trash.
     */
    private Predicate createNotExpiredPredicate(final CriteriaBuilder cb, final Root<Note> root,
            final LocalDateTime now) {
        final Expression<LocalDateTime> expiresAt = root.get(Note_.expiresAt);
        return cb.or(cb.notEqual(root.get(Note_.STATUS), NoteStatus.ACTIVE),
                cb.isNull(expiresAt),
                cb.greaterThanOrEqualTo(expiresAt, now));
    }

    /**
     * Standalone notes are private to their creator; notes attached to a business entity are
     * visible to everyone.
     *
     * @return the predicate or {@code null} if no user is known
     */
    private Predicate createVisiblePredicate(final CriteriaBuilder cb, final Root<Note> root,
            final String user) {
        if (user == null) {
            return null;
        }
        return cb.or(cb.isNotNull(root.get(Note_.BUSINESS_MODULE)),
                cb.isNull(root.get(Note_.CREATOR)),
                cb.equal(root.get(Note_.CREATOR), user));
    }

    private List<Order> createSummaryOrder(final CriteriaBuilder cb, final Root<Note> root,
            final List<SortRequestDTO> sort) {
        final List<Order> orders = new ArrayList<>();
        if (sort != null) {
            sort.stream()
                    .filter(entry -> SORTABLE_FIELDS.contains(entry.getField()))
                    .forEach(entry -> orders.add(entry.getOrder() == SortOrder.DESC
                                                 ? cb.desc(root.get(entry.getField()))
                                                 : cb.asc(root.get(entry.getField()))));
        }
        if (orders.isEmpty()) {
            orders.add(cb.desc(root.get(Note_.PINNED)));
            orders.add(cb.desc(root.get(Note_.UPDATED)));
        }
        orders.add(cb.asc(root.get(Note_.ID)));
        return orders;
    }

    private static int valueOrDefault(final Integer value, final int defaultValue) {
        return value == null ? defaultValue : value.intValue();
    }
}
