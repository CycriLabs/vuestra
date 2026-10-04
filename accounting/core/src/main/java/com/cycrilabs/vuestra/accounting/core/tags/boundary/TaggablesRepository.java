package com.cycrilabs.vuestra.accounting.core.tags.boundary;

import java.util.Collection;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;

import com.cycrilabs.vuestra.accounting.core.tags.entity.Tag;
import com.cycrilabs.vuestra.accounting.core.tags.entity.Taggable;
import com.cycrilabs.vuestra.accounting.core.tags.entity.Taggable_;

import io.quarkus.hibernate.orm.PersistenceUnit;

@ApplicationScoped
public class TaggablesRepository {
    @Inject
    @PersistenceUnit("accounting")
    EntityManager entityManager;

    public Collection<Tag> findByTaggableId(final UUID taggableId, final String type) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Tag> query = cb.createQuery(Tag.class);

        final Root<Taggable> taggable = query.from(Taggable.class);
        final Join<Taggable, Tag> tag = taggable.join(Taggable_.TAG, JoinType.INNER);
        query.select(tag)
                .where(
                        cb.and(
                                cb.equal(taggable.get(Taggable_.TAGGABLE_ID), taggableId),
                                cb.equal(taggable.get(Taggable_.TYPE), type)
                        )
                )
                .distinct(true);

        return entityManager.createQuery(query).getResultList();
    }

    /**
     * Removes all tags of the record, e.g. before the record is deleted.
     */
    public void removeAll(final UUID taggableId, final String type) {
        entityManager.createNamedQuery(Taggable.DELETE_BY_TAGGABLE)
                .setParameter("type", type)
                .setParameter("taggableId", taggableId)
                .executeUpdate();
    }

    public void remove(final UUID taggableId, final UUID tagId, final String type) {
        entityManager.createNamedQuery(Taggable.DELETE_BY_TAGGABLE_AND_TAG)
                .setParameter("type", type)
                .setParameter("taggableId", taggableId)
                .setParameter("tagId", tagId)
                .executeUpdate();
    }

    public void persist(final UUID id, final Tag tag, final String type) {
        final Taggable taggable = new Taggable();
        taggable.setTag(tag);
        taggable.setTaggableId(id);
        taggable.setType(type);

        entityManager.persist(taggable);
    }
}
