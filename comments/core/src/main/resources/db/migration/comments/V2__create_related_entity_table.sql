-- Table for the related entities of comments
-- (com.cycrilabs.vuestra.comments.core.comments.entity.RelatedEntity).
CREATE TABLE related_entity
(
    -- BaseEntity
    id                  UUID          NOT NULL,
    creator             VARCHAR(255),
    created             TIMESTAMP(6),
    updated             TIMESTAMP(6),
    -- BusinessRelationEntity
    business_type       VARCHAR(255)  NOT NULL,
    business_identifier VARCHAR(255)  NOT NULL,
    -- RelatedEntity
    comment_id          UUID          NOT NULL,

    CONSTRAINT pk_related_entity PRIMARY KEY (id),
    CONSTRAINT fk_comment FOREIGN KEY (comment_id) REFERENCES comment (id)
);

-- Supports CommentsRepository#findAll/#count when filtering on the related entities.
CREATE INDEX idx_related_entity_business_relation
    ON related_entity (business_type, business_identifier, comment_id);

-- Supports loading the related entities of comments.
CREATE INDEX idx_related_entity_comment
    ON related_entity (comment_id);
