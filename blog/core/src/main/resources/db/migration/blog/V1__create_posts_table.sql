-- Table for the blog domain (com.cycrilabs.vuestra.blog.core.posts.entity.Post).
-- The schema is created and set as default by Flyway (quarkus.flyway.blog.schemas=blog).
CREATE TABLE posts
(
    -- BaseEntity
    id        UUID           NOT NULL,
    creator   VARCHAR(255),
    created   TIMESTAMP(6),
    updated   TIMESTAMP(6),
    -- Post
    title     VARCHAR(255)   NOT NULL,
    slug      VARCHAR(255)   NOT NULL,
    image_url VARCHAR(255),
    content   VARCHAR(32600) NOT NULL,

    CONSTRAINT pk_posts PRIMARY KEY (id),
    -- The slug is the natural id of a post (@NaturalId).
    CONSTRAINT uk_posts_slug UNIQUE (slug)
);
