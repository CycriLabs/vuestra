-- Notebooks grouping the notes of a person.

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
ALTER TABLE notes
    ADD COLUMN notebook_id UUID;

CREATE INDEX idx_notes_notebook
    ON notes (notebook_id);
