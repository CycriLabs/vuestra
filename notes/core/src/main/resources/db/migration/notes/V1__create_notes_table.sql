-- Table for the notes domain (com.cycrilabs.vuestra.notes.core.notes.entity.Note).
-- The schema is created and set as default by Flyway (quarkus.flyway.notes.schemas=notes).
CREATE TABLE notes
(
    -- BaseEntity
    id                  UUID           NOT NULL,
    creator             VARCHAR(255),
    created             TIMESTAMP(6),
    updated             TIMESTAMP(6),
    -- Note
    name                VARCHAR(255)   NOT NULL,
    order_index         INTEGER        NOT NULL,
    content             VARCHAR(32600),
    status              VARCHAR(255)   NOT NULL,
    business_module     VARCHAR(255),
    business_type       VARCHAR(255),
    business_identifier VARCHAR(255),

    CONSTRAINT pk_notes PRIMARY KEY (id)
);

-- Notes are looked up by the business object they are attached to.
CREATE INDEX idx_notes_business_relation
    ON notes (business_module, business_type, business_identifier);
