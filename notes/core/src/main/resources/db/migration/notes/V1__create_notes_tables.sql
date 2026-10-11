-- Tables for the notes domain: notebooks, notes with tags, links between notes, versions and
-- visits.
-- The schema is created and set as default by Flyway (quarkus.flyway.notes.schemas=notes).

-- com.cycrilabs.vuestra.notes.core.notebooks.entity.Notebook
CREATE TABLE notebooks
(
    -- BaseEntity
    id          UUID         NOT NULL,
    creator     VARCHAR(255),
    created     TIMESTAMP(6),
    updated     TIMESTAMP(6),
    -- Notebook
    name        VARCHAR(255) NOT NULL,
    color       VARCHAR(255),
    icon        VARCHAR(255),
    parent_id   UUID,
    order_index INTEGER      NOT NULL,

    CONSTRAINT pk_notebooks PRIMARY KEY (id)
);

CREATE INDEX idx_notebooks_creator
    ON notebooks (creator);

-- com.cycrilabs.vuestra.notes.core.notes.entity.Note
-- Content, body and plain text are mapped with columnDefinition "text".
CREATE TABLE notes
(
    -- BaseEntity
    id                  UUID         NOT NULL,
    creator             VARCHAR(255),
    created             TIMESTAMP(6),
    updated             TIMESTAMP(6),
    -- Note
    name                VARCHAR(255) NOT NULL,
    order_index         INTEGER      NOT NULL,
    content             TEXT,
    status              VARCHAR(255) NOT NULL,
    business_module     VARCHAR(255),
    business_type       VARCHAR(255),
    business_identifier VARCHAR(255),
    type                VARCHAR(255) NOT NULL,
    notebook_id         UUID,
    pinned              BOOLEAN      NOT NULL,
    body                TEXT,
    plain_text          TEXT,
    expires_at          TIMESTAMP(6),

    CONSTRAINT pk_notes PRIMARY KEY (id)
);

-- Notes are looked up by the business object they are attached to.
CREATE INDEX idx_notes_business_relation
    ON notes (business_module, business_type, business_identifier);

CREATE INDEX idx_notes_notebook
    ON notes (notebook_id);

CREATE INDEX idx_notes_creator_status
    ON notes (creator, status);

-- Element collection Note#tags
CREATE TABLE note_tags
(
    note_id UUID        NOT NULL,
    tag     VARCHAR(64) NOT NULL,

    CONSTRAINT pk_note_tags PRIMARY KEY (note_id, tag),
    CONSTRAINT fk_note_tags_note FOREIGN KEY (note_id) REFERENCES notes (id)
);

CREATE INDEX idx_note_tags_tag
    ON note_tags (tag);

-- Element collection Note#linkedNoteIds (outgoing links); the target is not a foreign key, as
-- links may point to notes that do not exist (anymore).
CREATE TABLE note_links
(
    source_id UUID NOT NULL,
    target_id UUID NOT NULL,

    CONSTRAINT pk_note_links PRIMARY KEY (source_id, target_id),
    CONSTRAINT fk_note_links_source FOREIGN KEY (source_id) REFERENCES notes (id)
);

CREATE INDEX idx_note_links_target
    ON note_links (target_id);

-- com.cycrilabs.vuestra.notes.core.notes.entity.NoteVersion
CREATE TABLE note_versions
(
    -- BaseEntity
    id      UUID         NOT NULL,
    creator VARCHAR(255),
    created TIMESTAMP(6),
    updated TIMESTAMP(6),
    -- NoteVersion
    note_id UUID         NOT NULL,
    kind    VARCHAR(255) NOT NULL,
    label   VARCHAR(255),
    name    VARCHAR(255) NOT NULL,
    content TEXT,
    body    TEXT,

    CONSTRAINT pk_note_versions PRIMARY KEY (id),
    CONSTRAINT fk_note_versions_note FOREIGN KEY (note_id) REFERENCES notes (id)
);

CREATE INDEX idx_note_versions_note
    ON note_versions (note_id, created);

-- com.cycrilabs.vuestra.notes.core.notes.entity.NoteVisit; the creator is the visiting person.
CREATE TABLE note_visits
(
    -- BaseEntity
    id      UUID         NOT NULL,
    creator VARCHAR(255),
    created TIMESTAMP(6),
    updated TIMESTAMP(6),
    -- NoteVisit
    note_id UUID         NOT NULL,
    visited TIMESTAMP(6) NOT NULL,

    CONSTRAINT pk_note_visits PRIMARY KEY (id),
    CONSTRAINT uq_note_visits_note_creator UNIQUE (note_id, creator),
    CONSTRAINT fk_note_visits_note FOREIGN KEY (note_id) REFERENCES notes (id)
);

CREATE INDEX idx_note_visits_creator
    ON note_visits (creator, visited);
