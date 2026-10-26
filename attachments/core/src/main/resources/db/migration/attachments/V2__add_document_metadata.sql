-- Document metadata of attachments: description, document type, tags and content hash.

ALTER TABLE attachment
    ADD COLUMN description   TEXT,
    ADD COLUMN document_type VARCHAR(255),
    ADD COLUMN content_hash  VARCHAR(64);

-- Attachments with the same content are found by their hash (duplicate detection).
CREATE INDEX idx_attachment_content_hash
    ON attachment (content_hash);

-- com.cycrilabs.vuestra.attachments.core.attachments.entity.Attachment#tags
CREATE TABLE attachment_tags
(
    attachment_id UUID        NOT NULL,
    tag           VARCHAR(64) NOT NULL,

    CONSTRAINT pk_attachment_tags PRIMARY KEY (attachment_id, tag),
    CONSTRAINT fk_attachment_tags_attachment FOREIGN KEY (attachment_id) REFERENCES attachment (id)
);

CREATE INDEX idx_attachment_tags_tag
    ON attachment_tags (tag);
