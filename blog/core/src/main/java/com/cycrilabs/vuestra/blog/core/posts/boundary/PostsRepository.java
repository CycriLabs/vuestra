package com.cycrilabs.vuestra.blog.core.posts.boundary;

import java.util.stream.Stream;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import com.cycrilabs.vuestra.blog.core.posts.entity.Post;
import com.cycrilabs.vuestra.blog.core.posts.entity.Post_;

import io.quarkus.hibernate.orm.PersistenceUnit;

@ApplicationScoped
public class PostsRepository {
    @Inject
    @PersistenceUnit("blog")
    EntityManager entityManager;

    public Post findBySlug(final String slug) {
        try {
            return entityManager.createNamedQuery(Post.FIND_BY_SLUG, Post.class)
                    .setParameter(Post_.SLUG, slug)
                    .getSingleResult();
        } catch (final NoResultException e) {
            return null;
        }
    }

    public Stream<Post> findAll(final Integer skip, final Integer top) {
        return entityManager.createNamedQuery(Post.FIND_ALL, Post.class)
                .setFirstResult(skip.intValue())
                .setMaxResults(top.intValue())
                .getResultStream();
    }

    public Long count() {
        return entityManager.createNamedQuery(Post.COUNT, Long.class)
                .getSingleResult();
    }

    public void persist(final Post post) {
        entityManager.persist(post);
    }
}
