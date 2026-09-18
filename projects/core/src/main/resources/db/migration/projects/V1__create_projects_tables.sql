-- Tables for the projects domain (com.cycrilabs.vuestra.projects.core).
-- The schema is created and set as default by Flyway (quarkus.flyway.projects.schemas=projects).
-- Issue and Milestone are audited with Hibernate Envers, so this script also creates the
-- revision table, its sequence and the '_aud' tables.

-- com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow
CREATE TABLE workflow
(
    -- BaseEntity
    id          UUID           NOT NULL,
    creator     VARCHAR(255),
    created     TIMESTAMP(6),
    updated     TIMESTAMP(6),
    -- Workflow
    name        VARCHAR(255)   NOT NULL,
    description VARCHAR(32600),
    standard    BOOLEAN        NOT NULL DEFAULT FALSE,
    deleted     BOOLEAN        NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_workflow PRIMARY KEY (id),
    CONSTRAINT uk_workflow_name UNIQUE (name)
);

-- com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState
CREATE TABLE workflow_state
(
    -- BaseEntity
    id          UUID           NOT NULL,
    creator     VARCHAR(255),
    created     TIMESTAMP(6),
    updated     TIMESTAMP(6),
    -- WorkflowState
    name        VARCHAR(255)   NOT NULL,
    description VARCHAR(32600),
    color       VARCHAR(50),
    position    INTEGER,
    workflow_id UUID           NOT NULL,

    CONSTRAINT pk_workflow_state PRIMARY KEY (id),
    CONSTRAINT uk_workflow_state_name UNIQUE (workflow_id, name)
);

-- com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowTransition
CREATE TABLE workflow_transition
(
    -- BaseEntity
    id            UUID           NOT NULL,
    creator       VARCHAR(255),
    created       TIMESTAMP(6),
    updated       TIMESTAMP(6),
    -- WorkflowTransition
    name          VARCHAR(255)   NOT NULL,
    description   VARCHAR(32600),
    color         VARCHAR(50),
    workflow_id   UUID           NOT NULL,
    from_state_id UUID           NOT NULL,
    to_state_id   UUID           NOT NULL,

    CONSTRAINT pk_workflow_transition PRIMARY KEY (id),
    CONSTRAINT uk_workflow_transition UNIQUE (workflow_id, from_state_id, to_state_id)
);

-- com.cycrilabs.vuestra.projects.core.projects.entity.Project
CREATE TABLE project
(
    -- BaseEntity
    id               UUID           NOT NULL,
    creator          VARCHAR(255),
    created          TIMESTAMP(6),
    updated          TIMESTAMP(6),
    -- Project
    title            VARCHAR(255)   NOT NULL,
    slug             VARCHAR(255)   NOT NULL,
    description      VARCHAR(32600),
    issue_pattern_id VARCHAR(512),
    state            VARCHAR(255)   NOT NULL,
    type             VARCHAR(255)   NOT NULL,
    manager          VARCHAR(255),
    start_date       TIMESTAMP(6),
    due_date         TIMESTAMP(6),
    deleted          BOOLEAN        NOT NULL DEFAULT FALSE,
    workflow_id      UUID,

    CONSTRAINT pk_project PRIMARY KEY (id),
    CONSTRAINT uk_slug UNIQUE (slug)
);

-- com.cycrilabs.vuestra.projects.core.milestones.entity.Milestone
CREATE TABLE milestone
(
    -- BaseEntity
    id          UUID         NOT NULL,
    creator     VARCHAR(255),
    created     TIMESTAMP(6),
    updated     TIMESTAMP(6),
    -- Milestone
    version     VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    start_date  DATE,
    due_date    DATE,
    deleted     BOOLEAN      NOT NULL DEFAULT FALSE,
    closed      BOOLEAN      NOT NULL DEFAULT FALSE,
    project_id  UUID,

    CONSTRAINT pk_milestone PRIMARY KEY (id),
    CONSTRAINT cuk_project_version UNIQUE (version, project_id)
);

-- com.cycrilabs.vuestra.projects.core.issues.entity.Issue
CREATE TABLE issue
(
    -- BaseEntity
    id                UUID           NOT NULL,
    creator           VARCHAR(255),
    created           TIMESTAMP(6),
    updated           TIMESTAMP(6),
    -- Issue
    title             VARCHAR(255)   NOT NULL,
    business_id       VARCHAR(512)   NOT NULL,
    description       VARCHAR(32600),
    type              VARCHAR(255)   NOT NULL,
    priority          VARCHAR(255)   NOT NULL,
    start_date        TIMESTAMP(6),
    due_date          TIMESTAMP(6),
    -- Estimation in minutes for working on the issue.
    estimation        BIGINT,
    assignee          VARCHAR(255),
    deleted           BOOLEAN        NOT NULL DEFAULT FALSE,
    project_id        UUID,
    milestone_id      UUID,
    parent_id         UUID,
    workflow_state_id UUID,

    CONSTRAINT pk_issue PRIMARY KEY (id),
    CONSTRAINT cuk_project_businessId UNIQUE (business_id, project_id)
);

-- com.cycrilabs.vuestra.projects.core.issues.entity.IssueRelationship
CREATE TABLE issue_relationship
(
    -- BaseEntity
    id              UUID         NOT NULL,
    creator         VARCHAR(255),
    created         TIMESTAMP(6),
    updated         TIMESTAMP(6),
    -- IssueRelationship
    type            VARCHAR(255) NOT NULL,
    source_issue_id UUID         NOT NULL,
    target_issue_id UUID         NOT NULL,

    CONSTRAINT pk_issue_relationship PRIMARY KEY (id),
    CONSTRAINT uk_source_target_type UNIQUE (source_issue_id, target_issue_id, type)
);

-- Envers revision table
-- (com.cycrilabs.vuestra.projects.core.issues.entity.RevisionInfo extends RevisionMapping).
CREATE SEQUENCE revision_info_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE revision_info
(
    id        INTEGER NOT NULL,
    timestamp BIGINT  NOT NULL,
    modifier  VARCHAR(255),

    CONSTRAINT pk_revision_info PRIMARY KEY (id)
);

-- Envers audit table for Issue. 'revend' is written by the ValidityAuditStrategy; the columns of
-- BaseEntity and the @NotAudited relations are not audited.
CREATE TABLE issue_aud
(
    id                UUID    NOT NULL,
    rev               INTEGER NOT NULL,
    revtype           SMALLINT,
    revend            INTEGER,
    title             VARCHAR(255),
    business_id       VARCHAR(512),
    description       VARCHAR(32600),
    type              VARCHAR(255),
    priority          VARCHAR(255),
    start_date        TIMESTAMP(6),
    due_date          TIMESTAMP(6),
    estimation        BIGINT,
    assignee          VARCHAR(255),
    deleted           BOOLEAN,
    workflow_state_id UUID,

    CONSTRAINT pk_issue_aud PRIMARY KEY (rev, id)
);

-- Envers audit table for Milestone.
CREATE TABLE milestone_aud
(
    id          UUID    NOT NULL,
    rev         INTEGER NOT NULL,
    revtype     SMALLINT,
    revend      INTEGER,
    version     VARCHAR(255),
    description VARCHAR(255),
    start_date  DATE,
    due_date    DATE,
    deleted     BOOLEAN,
    closed      BOOLEAN,

    CONSTRAINT pk_milestone_aud PRIMARY KEY (rev, id)
);

-- Foreign keys; the names are the ones declared by the @ForeignKey annotations.
ALTER TABLE workflow_state
    ADD CONSTRAINT fk_workflow FOREIGN KEY (workflow_id) REFERENCES workflow (id);
ALTER TABLE workflow_transition
    ADD CONSTRAINT fk_workflow FOREIGN KEY (workflow_id) REFERENCES workflow (id);
ALTER TABLE workflow_transition
    ADD CONSTRAINT fk_from_state FOREIGN KEY (from_state_id) REFERENCES workflow_state (id);
ALTER TABLE workflow_transition
    ADD CONSTRAINT fk_to_state FOREIGN KEY (to_state_id) REFERENCES workflow_state (id);
ALTER TABLE project
    ADD CONSTRAINT fk_workflow_id FOREIGN KEY (workflow_id) REFERENCES workflow (id);
ALTER TABLE milestone
    ADD CONSTRAINT fk_project FOREIGN KEY (project_id) REFERENCES project (id);
ALTER TABLE issue
    ADD CONSTRAINT fk_project FOREIGN KEY (project_id) REFERENCES project (id);
ALTER TABLE issue
    ADD CONSTRAINT fk_milestone FOREIGN KEY (milestone_id) REFERENCES milestone (id);
ALTER TABLE issue
    ADD CONSTRAINT fk_parent_issue FOREIGN KEY (parent_id) REFERENCES issue (id);
ALTER TABLE issue
    ADD CONSTRAINT fk_workflow_state FOREIGN KEY (workflow_state_id) REFERENCES workflow_state (id);
ALTER TABLE issue_relationship
    ADD CONSTRAINT fk_source_issue FOREIGN KEY (source_issue_id) REFERENCES issue (id);
ALTER TABLE issue_relationship
    ADD CONSTRAINT fk_target_issue FOREIGN KEY (target_issue_id) REFERENCES issue (id);
ALTER TABLE issue_aud
    ADD CONSTRAINT fk_issue_aud_revision FOREIGN KEY (rev) REFERENCES revision_info (id);
ALTER TABLE issue_aud
    ADD CONSTRAINT fk_issue_aud_revend FOREIGN KEY (revend) REFERENCES revision_info (id);
ALTER TABLE milestone_aud
    ADD CONSTRAINT fk_milestone_aud_revision FOREIGN KEY (rev) REFERENCES revision_info (id);
ALTER TABLE milestone_aud
    ADD CONSTRAINT fk_milestone_aud_revend FOREIGN KEY (revend) REFERENCES revision_info (id);

CREATE INDEX idx_project_workflow_id
    ON project (workflow_id);
CREATE INDEX idx_milestone_project_id
    ON milestone (project_id);
CREATE INDEX idx_issue_project_id
    ON issue (project_id);
CREATE INDEX idx_issue_milestone_id
    ON issue (milestone_id);
CREATE INDEX idx_issue_parent_id
    ON issue (parent_id);
CREATE INDEX idx_issue_workflow_state_id
    ON issue (workflow_state_id);
CREATE INDEX idx_issue_relationship_target_issue_id
    ON issue_relationship (target_issue_id);
CREATE INDEX idx_workflow_transition_from_state_id
    ON workflow_transition (from_state_id);
CREATE INDEX idx_workflow_transition_to_state_id
    ON workflow_transition (to_state_id);
CREATE INDEX idx_issue_aud_revend
    ON issue_aud (revend);
CREATE INDEX idx_milestone_aud_revend
    ON milestone_aud (revend);
