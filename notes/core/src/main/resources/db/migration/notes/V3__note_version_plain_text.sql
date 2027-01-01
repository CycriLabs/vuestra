-- The search text of canvas and PDF notes comes from the client and cannot be calculated again when
-- a version is restored.

ALTER TABLE note_versions
    ADD COLUMN plain_text TEXT;
