-- Tables for the attachments domain (com.cycrilabs.vuestra.attachments.core.attachments).
-- The schema is created and set as default by Flyway
-- (quarkus.flyway.attachments.schemas=attachments).

-- com.cycrilabs.vuestra.attachments.core.attachments.entity.Attachment
CREATE TABLE attachment
(
    -- BaseEntity
    id                  UUID         NOT NULL,
    creator             VARCHAR(255),
    created             TIMESTAMP(6),
    updated             TIMESTAMP(6),
    -- Attachment
    display_name        VARCHAR(255) NOT NULL,
    original_name       VARCHAR(255) NOT NULL,
    file_type           VARCHAR(255) NOT NULL,
    size                BIGINT       NOT NULL,
    status              VARCHAR(255) NOT NULL,
    business_module     VARCHAR(255) NOT NULL,
    business_type       VARCHAR(255),
    business_identifier VARCHAR(255),

    CONSTRAINT pk_attachment PRIMARY KEY (id)
);

-- com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentBinary
-- Shares its primary key with the attachment it belongs to (@MapsId). The payload is mapped as
-- @Lob Blob, which Hibernate maps to a PostgreSQL large object (oid).
CREATE TABLE attachment_binary
(
    attachment_id UUID NOT NULL,
    binary_data   OID,

    CONSTRAINT pk_attachment_binary PRIMARY KEY (attachment_id)
);

-- com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentEntityLink
CREATE TABLE attachment_entity_link
(
    -- BaseEntity
    id                  UUID         NOT NULL,
    creator             VARCHAR(255),
    created             TIMESTAMP(6),
    updated             TIMESTAMP(6),
    -- AttachmentEntityLink
    attachment_id       UUID         NOT NULL,
    business_module     VARCHAR(255) NOT NULL,
    business_type       VARCHAR(255) NOT NULL,
    business_identifier VARCHAR(255) NOT NULL,

    CONSTRAINT pk_attachment_entity_link PRIMARY KEY (id)
);

ALTER TABLE attachment_binary
    ADD CONSTRAINT fk_attachment_binary_attachment
        FOREIGN KEY (attachment_id) REFERENCES attachment (id);

-- Name declared by the @ForeignKey annotation on AttachmentEntityLink#attachment.
ALTER TABLE attachment_entity_link
    ADD CONSTRAINT fk_attachment_entity_link_attachment
        FOREIGN KEY (attachment_id) REFERENCES attachment (id);

CREATE INDEX idx_attachment_entity_link_attachment_id
    ON attachment_entity_link (attachment_id);
-- Links are resolved from the business object side as well.
CREATE INDEX idx_attachment_entity_link_business_relation
    ON attachment_entity_link (business_module, business_type, business_identifier);
CREATE INDEX idx_attachment_business_relation
    ON attachment (business_module, business_type, business_identifier);
