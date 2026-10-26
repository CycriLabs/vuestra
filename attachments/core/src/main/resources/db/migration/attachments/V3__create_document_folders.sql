-- Folders organizing attachments (com.cycrilabs.vuestra.attachments.core.folders).

-- com.cycrilabs.vuestra.attachments.core.folders.entity.DocumentFolder
CREATE TABLE document_folder
(
    -- BaseEntity
    id        UUID         NOT NULL,
    creator   VARCHAR(255),
    created   TIMESTAMP(6),
    updated   TIMESTAMP(6),
    -- DocumentFolder
    name      VARCHAR(255) NOT NULL,
    parent_id UUID,

    CONSTRAINT pk_document_folder PRIMARY KEY (id),
    CONSTRAINT fk_document_folder_parent FOREIGN KEY (parent_id) REFERENCES document_folder (id)
);

CREATE INDEX idx_document_folder_parent_id
    ON document_folder (parent_id);

ALTER TABLE attachment
    ADD COLUMN folder_id UUID,
    ADD CONSTRAINT fk_attachment_folder FOREIGN KEY (folder_id) REFERENCES document_folder (id);

CREATE INDEX idx_attachment_folder_id
    ON attachment (folder_id);
