package com.cycrilabs.vuestra.blog.core.posts.entity;

import java.time.LocalDate;
import java.time.ZoneId;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.NaturalId;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.utility.strings.Slugifier;

@Getter
@Setter
@Entity
@NamedQuery(name = Post.FIND_ALL, query = "SELECT p FROM Post p ")
@NamedQuery(name = Post.FIND_BY_SLUG,
        query = "SELECT p FROM Post p WHERE p.slug = :" + Post.COLUMN_SLUG)
@NamedQuery(name = Post.COUNT, query = "SELECT COUNT(p) FROM Post p")
@Table(name = "posts")
public class Post extends BaseEntity {
    public static final String FIND_ALL = "Post.findAll";
    public static final String FIND_BY_SLUG = "Post.findBySlug";
    public static final String COUNT = "Post.count";

    public static final String COLUMN_SLUG = "slug";

    @NotBlank
    private String title;
    @NotBlank
    @NaturalId
    @Column(nullable = false, unique = true)
    private String slug;
    private String imageUrl;
    @NotBlank
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String content;

    @Override
    protected void prePersist() {
        super.prePersist();
        slug = Slugifier.slugify(title,
                LocalDate.ofInstant(getCreated(), ZoneId.systemDefault()));
    }
}
