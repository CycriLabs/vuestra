-- Start and due dates of projects and issues are days, like the ones of milestones and sprints. The
-- time of the existing values is dropped.

ALTER TABLE project
    ALTER COLUMN start_date TYPE DATE USING start_date::DATE,
    ALTER COLUMN due_date TYPE DATE USING due_date::DATE;

ALTER TABLE issue
    ALTER COLUMN start_date TYPE DATE USING start_date::DATE,
    ALTER COLUMN due_date TYPE DATE USING due_date::DATE;

ALTER TABLE issue_aud
    ALTER COLUMN start_date TYPE DATE USING start_date::DATE,
    ALTER COLUMN due_date TYPE DATE USING due_date::DATE;
