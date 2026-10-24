-- Sprint of issues (com.cycrilabs.vuestra.projects.core.issues).

-- com.cycrilabs.vuestra.projects.core.issues.entity.Issue#sprintId; NULL means the issue is in the
-- backlog. Audited like the workflow state.
ALTER TABLE issue
    ADD COLUMN sprint_id UUID;
ALTER TABLE issue_aud
    ADD COLUMN sprint_id UUID;

ALTER TABLE issue
    ADD CONSTRAINT fk_sprint FOREIGN KEY (sprint_id) REFERENCES sprint (id);

CREATE INDEX idx_issue_sprint_id
    ON issue (sprint_id);
