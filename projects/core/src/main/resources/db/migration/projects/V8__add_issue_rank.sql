-- Ranks of issues (com.cycrilabs.vuestra.projects.core.issues).

-- com.cycrilabs.vuestra.projects.core.issues.entity.Issue#rank, see IssueRanks. Ranks are ordered
-- by bytes, hence the C collation. They are not audited.
ALTER TABLE issue
    ADD COLUMN rank VARCHAR(255) COLLATE "C";

-- The existing issues of a project are ranked in the order they were created: c000, c001, ...,
-- c00z, c010, ... (integer ranks with three base 62 digits).
WITH ranked AS (SELECT id,
                       (ROW_NUMBER() OVER (PARTITION BY project_id ORDER BY created, id) - 1) AS n
                FROM issue),
     digits AS (SELECT '0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz' AS d)
UPDATE issue
SET rank = 'c'
    || SUBSTR(digits.d, CAST((ranked.n / 3844) % 62 AS INTEGER) + 1, 1)
    || SUBSTR(digits.d, CAST((ranked.n / 62) % 62 AS INTEGER) + 1, 1)
    || SUBSTR(digits.d, CAST(ranked.n % 62 AS INTEGER) + 1, 1)
FROM ranked,
     digits
WHERE issue.id = ranked.id;

ALTER TABLE issue
    ALTER COLUMN rank SET NOT NULL;

CREATE INDEX idx_issue_project_id_rank
    ON issue (project_id, rank);
