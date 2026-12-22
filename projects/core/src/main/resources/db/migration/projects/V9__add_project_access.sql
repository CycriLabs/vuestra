-- Owner, visibility and access control list of projects (com.cycrilabs.vuestra.acl.ext).

-- com.cycrilabs.vuestra.projects.core.projects.entity.Project#ownership and #visibility
ALTER TABLE project
    ADD COLUMN owner_type VARCHAR(32),
    ADD COLUMN owner_id   UUID,
    ADD COLUMN visibility VARCHAR(32) NOT NULL DEFAULT 'PRIVATE';

-- Existing projects stay visible to all authenticated users. Their creator becomes the owner if
-- it is a person id; projects without such a creator have no owner and are read-only for all.
UPDATE project
SET visibility = 'AUTHENTICATED';
UPDATE project
SET owner_type = 'PERSON',
    owner_id   = CAST(creator AS UUID)
WHERE creator ~* '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$';

ALTER TABLE project
    ALTER COLUMN visibility DROP DEFAULT,
    ADD CONSTRAINT ck_project_owner CHECK ((owner_type IS NULL) = (owner_id IS NULL));

CREATE INDEX idx_project_owner
    ON project (owner_type, owner_id);

-- com.cycrilabs.vuestra.projects.core.projects.entity.ProjectAclEntry
CREATE TABLE project_acl
(
    -- BaseEntity
    id             UUID         NOT NULL,
    creator        VARCHAR(255),
    created        TIMESTAMP(6),
    updated        TIMESTAMP(6),
    -- AclEntryBase
    principal_type VARCHAR(32)  NOT NULL,
    principal_id   UUID         NOT NULL,
    permission     VARCHAR(32)  NOT NULL,
    -- ProjectAclEntry
    project_id     UUID         NOT NULL,

    CONSTRAINT pk_project_acl PRIMARY KEY (id),
    CONSTRAINT uk_project_acl_principal UNIQUE (project_id, principal_type, principal_id),
    CONSTRAINT fk_project_acl_project FOREIGN KEY (project_id) REFERENCES project (id)
);

CREATE INDEX idx_project_acl_principal
    ON project_acl (principal_type, principal_id);
