package com.cycrilabs.vuestra.attachments.core.attachments.boundary;

import java.time.Instant;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.AbstractQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.DocumentType;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.TagDTO;
import com.cycrilabs.vuestra.attachments.core.attachments.control.AttachmentStatistics;
import com.cycrilabs.vuestra.attachments.core.attachments.control.AttachmentStatusFilter;
import com.cycrilabs.vuestra.attachments.core.attachments.control.TagNormalizer;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.Attachment;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentBinary;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentEntityLink;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentEntityLink_;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentVersion;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.Attachment_;
import com.cycrilabs.vuestra.jpa.ext.control.LikePatterns;
import com.cycrilabs.vuestra.jpa.ext.control.SearchTerms;
import com.cycrilabs.vuestra.service.api.common.SortOrder;

import io.quarkus.hibernate.orm.PersistenceUnit;

@ApplicationScoped
public class AttachmentsRepository {
    @Inject
    @PersistenceUnit("attachments")
    EntityManager entityManager;

    public void persist(final Attachment attachment) {
        entityManager.persist(attachment);
    }

    public void persist(final AttachmentBinary attachmentBinary) {
        entityManager.persist(attachmentBinary);
    }

    public void flush() {
        entityManager.flush();
    }

    public Attachment findById(final UUID id) {
        return entityManager.find(Attachment.class, id);
    }

    public AttachmentBinary findByAttachment(final Attachment attachment) {
        return entityManager.find(AttachmentBinary.class, attachment.getId());
    }

    /**
     * Deletes the attachment with its content, previous versions, entity links and tags. The
     * large objects are removed by database triggers when the rows of the contents are deleted.
     */
    public void delete(final Attachment attachment) {
        // new content of the same transaction has to be written first: until then, the attachment
        // binary and its latest version refer to the same large object
        entityManager.flush();
        findVersions(attachment).forEach(entityManager::remove);
        entityManager.remove(findByAttachment(attachment));
        entityManager.remove(attachment);
        entityManager.flush();
    }

    /**
     * Keeps the current content of the attachment as a previous version. The content itself is
     * not copied: the version takes over the large object of the attachment binary, which must
     * get new content afterwards.
     */
    public void createVersionFromContent(final Attachment attachment) {
        entityManager.createQuery("""
                        INSERT INTO AttachmentVersion (id, creator, created, updated, attachment,
                            version, originalName, fileType, size, contentHash, binaryData)
                        SELECT :id, a.contentCreator, a.contentCreated, :now, a, a.version,
                            a.originalName, a.fileType, a.size, a.contentHash, b.binaryData
                        FROM AttachmentBinary b JOIN b.attachment a
                        WHERE a.id = :attachmentId
                        """)
                .setParameter("id", UUID.randomUUID())
                .setParameter("now", Instant.now())
                .setParameter("attachmentId", attachment.getId())
                .executeUpdate();
    }

    /**
     * @return the previous versions of the attachment, newest first
     */
    public List<AttachmentVersion> findVersions(final Attachment attachment) {
        return entityManager.createQuery("""
                        SELECT v FROM AttachmentVersion v
                        WHERE v.attachment = :attachment
                        ORDER BY v.version DESC
                        """, AttachmentVersion.class)
                .setParameter("attachment", attachment)
                .getResultList();
    }

    public Optional<AttachmentVersion> findVersion(final Attachment attachment,
            final int version) {
        return entityManager.createQuery("""
                        SELECT v FROM AttachmentVersion v
                        WHERE v.attachment = :attachment AND v.version = :version
                        """, AttachmentVersion.class)
                .setParameter("attachment", attachment)
                .setParameter("version", Integer.valueOf(version))
                .getResultStream()
                .findFirst();
    }

    public List<Attachment> findByFilter(final AttachmentsFilterRequestDTO filter) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        final CriteriaQuery<Attachment> cq = cb.createQuery(Attachment.class);
        final Root<Attachment> root = cq.from(Attachment.class);

        final Set<Predicate> predicates = createPredicates(cb, cq, root, filter);
        cq.select(root).distinct(true).where(predicates.toArray(Predicate[]::new))
                .orderBy(createOrderByClauses(cb, root, filter));

        final TypedQuery<Attachment> query = entityManager.createQuery(cq);
        query.setFirstResult(filter.getSkip().intValue());
        if (filter.getTop().intValue() > 0) {
            query.setMaxResults(filter.getTop().intValue());
        }
        return query.getResultList();
    }

    public Long countByFilter(final AttachmentsFilterRequestDTO filter) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        final CriteriaQuery<Long> query = cb.createQuery(Long.class);
        final Root<Attachment> root = query.from(Attachment.class);

        final Set<Predicate> predicates = createPredicates(cb, query, root, filter);
        query.select(cb.countDistinct(root)).where(predicates.toArray(Predicate[]::new));

        return entityManager.createQuery(query).getSingleResult();
    }

    /**
     * Counts the tags of the attachments of the given business module that are not deleted.
     *
     * @return the tags, most used first, then by name
     */
    public List<TagDTO> findTags(final String businessModule) {
        return entityManager.createQuery("""
                        SELECT new com.cycrilabs.vuestra.attachments.api.attachments.entity.TagDTO(
                            t, COUNT(a))
                        FROM Attachment a JOIN a.tags t
                        WHERE a.businessModule = :businessModule AND a.status <> :deleted
                        GROUP BY t
                        ORDER BY COUNT(a) DESC, t ASC
                        """, TagDTO.class)
                .setParameter("businessModule", businessModule)
                .setParameter("deleted", AttachmentStatus.DELETED)
                .getResultList();
    }

    /**
     * Groups the attachments of the given business module by status and document type.
     */
    public List<AttachmentStatistics.Group> findStatisticGroups(final String businessModule) {
        return entityManager.createQuery("""
                        SELECT a.status, a.documentType, COUNT(a), COALESCE(SUM(a.size), 0)
                        FROM Attachment a
                        WHERE a.businessModule = :businessModule
                        GROUP BY a.status, a.documentType
                        """, Object[].class)
                .setParameter("businessModule", businessModule)
                .getResultStream()
                .map(row -> new AttachmentStatistics.Group((AttachmentStatus) row[0],
                        (DocumentType) row[1], ((Number) row[2]).longValue(),
                        ((Number) row[3]).longValue()))
                .toList();
    }

    /**
     * Counts the attachments that are not deleted per folder.
     *
     * @return the counts by folder ID; folders without attachments are missing
     */
    public Map<UUID, Long> countByFolder(final Collection<UUID> folderIds) {
        if (folderIds.isEmpty()) {
            return Map.of();
        }
        return entityManager.createQuery("""
                        SELECT a.folderId, COUNT(a) FROM Attachment a
                        WHERE a.folderId IN :folderIds AND a.status <> :deleted
                        GROUP BY a.folderId
                        """, Object[].class)
                .setParameter("folderIds", folderIds)
                .setParameter("deleted", AttachmentStatus.DELETED)
                .getResultStream()
                .collect(Collectors.toMap(row -> (UUID) row[0],
                        row -> Long.valueOf(((Number) row[1]).longValue())));
    }

    /**
     * Moves all attachments of the given folder, deleted ones included, to the new folder.
     *
     * @param newFolderId the new folder, {@code null} removes the attachments from any folder
     */
    public void moveToFolder(final UUID folderId, final UUID newFolderId) {
        entityManager.createQuery(
                        "UPDATE Attachment a SET a.folderId = :newFolderId WHERE a.folderId = :folderId")
                .setParameter("newFolderId", newFolderId)
                .setParameter("folderId", folderId)
                .executeUpdate();
    }

    private Set<Predicate> createPredicates(final CriteriaBuilder cb, final AbstractQuery<?> cq,
            final Root<Attachment> root, final AttachmentsFilterRequestDTO filter) {
        final Set<Predicate> predicates = new HashSet<>();

        if (Objects.nonNull(filter.getOwningModule())) {
            predicates.add(cb.equal(root.get(Attachment_.BUSINESS_MODULE),
                    filter.getOwningModule()));
        }
        if (filter.isUnclassified()) {
            predicates.add(cb.isNull(root.get(Attachment_.DOCUMENT_TYPE)));
        } else if (Objects.nonNull(filter.getDocumentType())) {
            predicates.add(cb.equal(root.get(Attachment_.DOCUMENT_TYPE),
                    filter.getDocumentType()));
        }
        if (filter.isUnfiled()) {
            predicates.add(cb.isNull(root.get(Attachment_.FOLDER_ID)));
        } else if (Objects.nonNull(filter.getFolderId())) {
            predicates.add(cb.equal(root.get(Attachment_.FOLDER_ID), filter.getFolderId()));
        }
        if (Objects.nonNull(filter.getContentHash())) {
            predicates.add(cb.equal(root.get(Attachment_.CONTENT_HASH), filter.getContentHash()));
        }
        if (Objects.nonNull(filter.getFileType()) && !filter.getFileType().isBlank()) {
            predicates.add(cb.like(cb.lower(root.get(Attachment_.fileType)),
                    LikePatterns.startsWith(filter.getFileType().trim().toLowerCase(Locale.ROOT)),
                    LikePatterns.ESCAPE));
        }
        final String tag = TagNormalizer.normalize(filter.getTag());
        if (tag != null) {
            predicates.add(cb.isMember(tag, root.get(Attachment_.tags)));
        }
        for (final String word : SearchTerms.words(filter.getSearch())) {
            final String pattern = LikePatterns.contains(word);
            final Subquery<Integer> tagQuery = cq.subquery(Integer.class);
            final Root<Attachment> tagRoot = tagQuery.correlate(root);
            final Join<Attachment, String> tags = tagRoot.join(Attachment_.tags);
            tagQuery.select(cb.literal(Integer.valueOf(1)))
                    .where(cb.like(tags, pattern, LikePatterns.ESCAPE));

            predicates.add(cb.or(
                    cb.like(cb.lower(root.get(Attachment_.displayName)), pattern,
                            LikePatterns.ESCAPE),
                    cb.like(cb.lower(root.get(Attachment_.originalName)), pattern,
                            LikePatterns.ESCAPE),
                    cb.like(cb.lower(root.get(Attachment_.description)), pattern,
                            LikePatterns.ESCAPE),
                    cb.exists(tagQuery)));
        }

        // Check if any entity link filter is provided
        final boolean hasEntityLinkFilter = Objects.nonNull(filter.getBusinessModule())
                || Objects.nonNull(filter.getBusinessType())
                || Objects.nonNull(filter.getBusinessIdentifier());

        if (hasEntityLinkFilter) {
            // Join with entity links to search across all linked entities
            final Join<Attachment, AttachmentEntityLink> entityLinkJoin =
                    root.join(Attachment_.ENTITY_LINKS);

            final Set<Predicate> entityLinkPredicates = new HashSet<>();

            if (Objects.nonNull(filter.getBusinessModule())) {
                entityLinkPredicates.add(
                        cb.equal(entityLinkJoin.get(AttachmentEntityLink_.BUSINESS_MODULE),
                                filter.getBusinessModule()));
            }
            if (Objects.nonNull(filter.getBusinessType())) {
                entityLinkPredicates.add(
                        cb.equal(entityLinkJoin.get(AttachmentEntityLink_.BUSINESS_TYPE),
                                filter.getBusinessType()));
            }
            if (Objects.nonNull(filter.getBusinessIdentifier())) {
                entityLinkPredicates.add(
                        cb.equal(entityLinkJoin.get(AttachmentEntityLink_.BUSINESS_IDENTIFIER),
                                filter.getBusinessIdentifier()));
            }

            // Add all entity link predicates as AND conditions
            predicates.addAll(entityLinkPredicates);
        }

        AttachmentStatusFilter.allowedStatuses(filter)
                .map(statuses -> statuses.isEmpty()
                                 ? cb.disjunction()
                                 : root.get(Attachment_.STATUS).in(statuses))
                .ifPresent(predicates::add);

        return predicates;
    }

    private List<Order> createOrderByClauses(final CriteriaBuilder cb, final Root<Attachment> root,
            final AttachmentsFilterRequestDTO filterParams) {
        final Order issueDateOrder = cb.desc(root.get(Attachment_.CREATED));

        if (Objects.isNull(filterParams.getSort()) || filterParams.getSort().isEmpty()) {
            return List.of(issueDateOrder);
        }

        return filterParams.getSort()
                .stream()
                .map(sortParams -> sortParams.getOrder() == SortOrder.DESC
                                   ? cb.desc(root.get(sortParams.getField()))
                                   : cb.asc(root.get(sortParams.getField()))
                )
                .toList();
    }
}
