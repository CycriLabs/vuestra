-- Whole-number counters, placeholders in patterns and a restart of the counter
-- when the date part of the identifier changes.

ALTER TABLE business_identifier_definition
    ALTER COLUMN start TYPE BIGINT USING round(start)::BIGINT,
    ALTER COLUMN step TYPE BIGINT USING round(step)::BIGINT;

-- Identifiers used to be the pattern with the number appended.
UPDATE business_identifier_definition
SET pattern = pattern || '-<number>'
WHERE pattern NOT LIKE '%<number>%';

ALTER TABLE business_identifier
    ALTER COLUMN last TYPE BIGINT USING round(last)::BIGINT,
    -- The date parts of the last identifier; empty for patterns without dates.
    ADD COLUMN period TEXT NOT NULL DEFAULT '',
    -- Creation date of the last identifier.
    ADD COLUMN issued DATE;
