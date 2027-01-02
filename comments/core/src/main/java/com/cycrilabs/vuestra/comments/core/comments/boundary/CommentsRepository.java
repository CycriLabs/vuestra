package com.cycrilabs.vuestra.comments.core.comments.boundary;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.AbstractQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;

import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;
import com.cycrilabs.vuestra.comments.core.comments.entity.Comment;
import com.cycrilabs.vuestra.comments.core.comments.entity.Comment_;
import com.cycrilabs.vuestra.comments.core.comments.entity.RelatedEntity;
import com.cycrilabs.vuestra.comments.core.comments.entity.RelatedEntity_;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity_;
import com.cycrilabs.vuestra.jpa.ext.entity.BusinessRelationEntity_;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@ApplicationScoped
@Transactional
public class CommentsRepository {
    private static final Set<String> VALID_SORT_COLUMNS =
            Set.of(BaseEntity_.CREATED, BaseEntity_.UPDATED, BaseEntity_.ID,
                    BusinessRelationEntity_.BUSINESS_TYPE,
                    BusinessRelationEntity_.BUSINESS_IDENTIFIER, Comment_.DELETED,
                    Comment_.CONTENT);

    @Inject
    @PersistenceUnit("comments")
    EntityManager entityManager;

    public Comment findById(final UUID id) {
        try {
            return entityManager.createNamedQuery(Comment.FIND_BY_ID, Comment.class)
                    .setParameter(BaseEntity_.ID, id)
                    .getSingleResult();
        } catch (final NoResultException e) {
            return null;
        }
    }

    public Stream<Comment> findAll(final CommentRequestDTO commentRequest) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Comment> cr = cb.createQuery(Comment.class);
        final Root<Comment> root = cr.from(Comment.class);
        cr.select(root)
                .where(createPredicates(commentRequest, cb, cr, root))
                .orderBy(createOrders(commentRequest, cb, root));

        return entityManager.createQuery(cr)
                .setFirstResult(commentRequest.getSkip().intValue())
                .setMaxResults(commentRequest.getTop().intValue())
                .getResultStream();
    }

    public Long count(final CommentRequestDTO commentRequest) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Long> cr = cb.createQuery(Long.class);
        final Root<Comment> root = cr.from(Comment.class);
        cr.select(cb.count(root))
                .where(createPredicates(commentRequest, cb, cr, root));
        return entityManager.createQuery(cr)
                .getSingleResult();
    }

    private Predicate[] createPredicates(final CommentRequestDTO commentRequest,
            final CriteriaBuilder cb,
            final AbstractQuery<?> query,
            final Root<Comment> root) {
        final List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get(Comment_.DELETED), Boolean.FALSE));
        Optional.ofNullable(commentRequest.getBusinessType())
                .ifPresent(value -> predicates.add(
                        cb.equal(root.get(BusinessRelationEntity_.BUSINESS_TYPE), value)));
        Optional.ofNullable(commentRequest.getBusinessIdentifier())
                .ifPresent(value -> predicates.add(
                        cb.equal(root.get(BusinessRelationEntity_.BUSINESS_IDENTIFIER), value)));
        if (commentRequest.getRelatedEntityBusinessType() != null
                || commentRequest.getRelatedEntityBusinessIdentifier() != null) {
            predicates.add(cb.exists(createRelatedEntitySubquery(commentRequest, cb, query, root)));
        }
        return predicates.toArray(Predicate[]::new);
    }

    /**
     * Selects the related entities of the comment that match the related entity filters. Using a
     * subquery instead of a join ensures that a comment is returned only once, even if multiple of
     * its related entities match, and that both filters apply to the same related entity.
     */
    private Subquery<RelatedEntity> createRelatedEntitySubquery(
            final CommentRequestDTO commentRequest,
            final CriteriaBuilder cb,
            final AbstractQuery<?> query,
            final Root<Comment> root) {
        final Subquery<RelatedEntity> subquery = query.subquery(RelatedEntity.class);
        final Root<RelatedEntity> relatedEntity = subquery.from(RelatedEntity.class);
        final List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(relatedEntity.get(RelatedEntity_.COMMENT), root));
        Optional.ofNullable(commentRequest.getRelatedEntityBusinessType())
                .ifPresent(value -> predicates.add(
                        cb.equal(relatedEntity.get(BusinessRelationEntity_.BUSINESS_TYPE), value)));
        Optional.ofNullable(commentRequest.getRelatedEntityBusinessIdentifier())
                .ifPresent(value -> predicates.add(
                        cb.equal(relatedEntity.get(BusinessRelationEntity_.BUSINESS_IDENTIFIER),
                                value)));
        return subquery.select(relatedEntity)
                .where(predicates.toArray(Predicate[]::new));
    }

    private List<Order> createOrders(final CommentRequestDTO commentRequest,
            final CriteriaBuilder cb,
            final Root<Comment> root) {
        if (commentRequest.getSort()
                .stream()
                .noneMatch(sort -> VALID_SORT_COLUMNS.contains(sort.getField()))) {
            return List.of(cb.asc(root.get(BaseEntity_.CREATED)));
        }

        return commentRequest.getSort()
                .stream()
                .map(sort -> sort.isAscending()
                             ? cb.asc(root.get(sort.getField()))
                             : cb.desc(root.get(sort.getField())))
                .toList();
    }

    public void persist(final Comment post) throws DuplicateEntityKeyException {
        try {
            entityManager.persist(post);
        } catch (final ConstraintViolationException e) {
            // the message of the violation is written for developers
            final DuplicateEntityKeyException exception =
                    new DuplicateEntityKeyException("The comment cannot be stored.");
            exception.initCause(e);
            throw exception;
        }
    }
}
