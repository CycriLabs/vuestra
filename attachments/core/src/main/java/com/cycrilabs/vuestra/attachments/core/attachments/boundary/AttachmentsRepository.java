package com.cycrilabs.vuestra.attachments.core.attachments.boundary;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.attachments.core.attachments.control.AttachmentStatusFilter;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.Attachment;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentBinary;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentEntityLink;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentEntityLink_;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.Attachment_;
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

    public Attachment findById(final UUID id) {
        return entityManager.find(Attachment.class, id);
    }

    public AttachmentBinary findByAttachment(final Attachment attachment) {
        return entityManager.find(AttachmentBinary.class, attachment.getId());
    }

    public List<Attachment> findByFilter(final AttachmentsFilterRequestDTO filter) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        final CriteriaQuery<Attachment> cq = cb.createQuery(Attachment.class);
        final Root<Attachment> root = cq.from(Attachment.class);

        final Set<Predicate> predicates = createPredicates(cb, root, filter);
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

        final Set<Predicate> predicates = createPredicates(cb, root, filter);
        query.select(cb.countDistinct(root)).where(predicates.toArray(Predicate[]::new));

        return entityManager.createQuery(query).getSingleResult();
    }

    private Set<Predicate> createPredicates(final CriteriaBuilder cb, final Root<Attachment> root,
            final AttachmentsFilterRequestDTO filter) {
        final Set<Predicate> predicates = new HashSet<>();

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
