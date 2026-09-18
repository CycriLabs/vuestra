-- Table for the comments domain (com.cycrilabs.vuestra.comments.core.comments.entity.Comment).
CREATE TABLE comment
(
    -- BaseEntity
    id                  UUID          NOT NULL,
    creator             VARCHAR(255),
    created             TIMESTAMP(6),
    updated             TIMESTAMP(6),
    -- BusinessRelationEntity
    business_type       VARCHAR(255)  NOT NULL,
    business_identifier VARCHAR(255)  NOT NULL,
    -- Comment
    content             VARCHAR(512)  NOT NULL,
    status              VARCHAR(255)  NOT NULL,
    deleted             BOOLEAN       NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_comment PRIMARY KEY (id)
);

-- Supports CommentsRepository#findAll/#count, which always filter on the business relation
-- and on deleted = false.
CREATE INDEX idx_comment_business_relation
    ON comment (business_type, business_identifier, deleted);

-- Supports the default ordering by creation time.
CREATE INDEX idx_comment_created
    ON comment (created);
