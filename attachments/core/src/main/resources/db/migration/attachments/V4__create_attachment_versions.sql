-- Versions of the content of attachments.

ALTER TABLE attachment
    ADD COLUMN version         INTEGER NOT NULL DEFAULT 1,
    ADD COLUMN content_creator VARCHAR(255),
    ADD COLUMN content_created TIMESTAMP(6);

UPDATE attachment
SET content_creator = creator,
    content_created = created;

-- com.cycrilabs.vuestra.attachments.core.attachments.entity.AttachmentVersion
-- Takes over the large object (oid) of the attachment binary when new content is uploaded.
CREATE TABLE attachment_version
(
    -- BaseEntity
    id            UUID         NOT NULL,
    creator       VARCHAR(255),
    created       TIMESTAMP(6),
    updated       TIMESTAMP(6),
    -- AttachmentVersion
    attachment_id UUID         NOT NULL,
    version       INTEGER      NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    file_type     VARCHAR(255) NOT NULL,
    size          BIGINT       NOT NULL,
    content_hash  VARCHAR(64),
    binary_data   OID,

    CONSTRAINT pk_attachment_version PRIMARY KEY (id),
    CONSTRAINT fk_attachment_version_attachment
        FOREIGN KEY (attachment_id) REFERENCES attachment (id),
    CONSTRAINT uq_attachment_version UNIQUE (attachment_id, version)
);
