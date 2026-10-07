-- Extends the notes domain to a personal notes app: note types, notebooks, tags, links between
-- notes, versions, visits and scratch notes with an expiry.

-- com.cycrilabs.vuestra.notes.core.notes.entity.Note
-- Content, body and plain text are mapped with columnDefinition "text".
ALTER TABLE notes
    ALTER COLUMN content TYPE TEXT;

ALTER TABLE notes
    ADD COLUMN type        VARCHAR(255) NOT NULL DEFAULT 'PAGE',
    ADD COLUMN notebook_id UUID,
    ADD COLUMN pinned      BOOLEAN      NOT NULL DEFAULT FALSE,
    ADD COLUMN body        TEXT,
    ADD COLUMN plain_text  TEXT,
    ADD COLUMN expires_at  TIMESTAMP(6);

-- Best-effort plain text of the existing notes; new values are computed by the application.
UPDATE notes
SET plain_text = TRIM(REGEXP_REPLACE(
        REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(
                REGEXP_REPLACE(content, '<[^>]*>', ' ', 'g'),
                '&nbsp;', ' '), '&lt;', '<'), '&gt;', '>'), '&quot;', '"'), '&#39;', ''''),
                '&amp;', '&'),
        '\s+', ' ', 'g'))
WHERE content IS NOT NULL;

CREATE INDEX idx_notes_creator_status
    ON notes (creator, status);

CREATE INDEX idx_notes_notebook
    ON notes (notebook_id);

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
