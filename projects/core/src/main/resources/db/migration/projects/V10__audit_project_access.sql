-- Envers audit tables for the access of projects. 'revend' is written by the
-- ValidityAuditStrategy; the columns of BaseEntity are not audited.

-- com.cycrilabs.vuestra.projects.core.projects.entity.Project, only #ownership and #visibility
CREATE TABLE project_aud
(
    id         UUID    NOT NULL,
    rev        INTEGER NOT NULL,
    revtype    SMALLINT,
    revend     INTEGER,
    owner_type VARCHAR(32),
    owner_id   UUID,
    visibility VARCHAR(32),

    CONSTRAINT pk_project_aud PRIMARY KEY (rev, id),
    CONSTRAINT fk_project_aud_revision FOREIGN KEY (rev) REFERENCES revision_info (id),
    CONSTRAINT fk_project_aud_revend FOREIGN KEY (revend) REFERENCES revision_info (id)
);
CREATE INDEX idx_project_aud_revend
    ON project_aud (revend);

-- com.cycrilabs.vuestra.projects.core.projects.entity.ProjectAclEntry
CREATE TABLE project_acl_aud
(
    id             UUID    NOT NULL,
    rev            INTEGER NOT NULL,
    revtype        SMALLINT,
    revend         INTEGER,
    principal_type VARCHAR(32),
    principal_id   UUID,
    permission     VARCHAR(32),
    project_id     UUID,

    CONSTRAINT pk_project_acl_aud PRIMARY KEY (rev, id),
    CONSTRAINT fk_project_acl_aud_revision FOREIGN KEY (rev) REFERENCES revision_info (id),
    CONSTRAINT fk_project_acl_aud_revend FOREIGN KEY (revend) REFERENCES revision_info (id)
);
CREATE INDEX idx_project_acl_aud_revend
    ON project_acl_aud (revend);
CREATE INDEX idx_project_acl_aud_project_id
    ON project_acl_aud (project_id);

-- The ValidityAuditStrategy ends the previous revision of a changed row and fails if there is
-- none, so existing projects and entries start with one.
INSERT INTO revision_info (id, timestamp)
SELECT nextval('revision_info_seq'), CAST(EXTRACT(EPOCH FROM now()) * 1000 AS BIGINT)
WHERE EXISTS (SELECT 1 FROM project);
INSERT INTO project_aud (id, rev, revtype, owner_type, owner_id, visibility)
SELECT id, currval('revision_info_seq'), 0, owner_type, owner_id, visibility
FROM project;
INSERT INTO project_acl_aud (id, rev, revtype, principal_type, principal_id, permission,
                             project_id)
SELECT id, currval('revision_info_seq'), 0, principal_type, principal_id, permission, project_id
FROM project_acl;
