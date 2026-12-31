-- Tables for the agent-sessions domain (com.cycrilabs.vuestra.agentsessions.core).
-- The schema is created and set as default by Flyway (quarkus.flyway."agent-sessions".schemas).

-- com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession
-- owner_id, project_slug and agent_session_link.issue_id refer to other schemas, so they have no
-- foreign keys. parent_external_id has none either, as the parent may arrive later or never.
CREATE TABLE agent_session
(
    -- BaseEntity
    id                 UUID                        NOT NULL,
    creator            VARCHAR(255),
    created            TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    updated            TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    -- AgentSession
    external_id        VARCHAR(255)                NOT NULL,
    tool               VARCHAR(255)                NOT NULL,
    tool_version       VARCHAR(255)                NOT NULL,
    agent_role         VARCHAR(255)                NOT NULL,
    title              VARCHAR(512)                NOT NULL,
    project_slug       VARCHAR(255),
    repository         VARCHAR(255)                NOT NULL,
    branch             VARCHAR(255)                NOT NULL,
    start_time         TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    end_time           TIMESTAMP(6) WITH TIME ZONE,
    model              VARCHAR(255),
    input_tokens       BIGINT,
    output_tokens      BIGINT,
    cache_read_tokens  BIGINT,
    cache_write_tokens BIGINT,
    status             VARCHAR(32)                 NOT NULL,
    handoff_summary    TEXT,
    parent_external_id VARCHAR(255),
    owner_type         VARCHAR(32)                 NOT NULL,
    owner_id           UUID                        NOT NULL,
    visibility         VARCHAR(32)                 NOT NULL,

    CONSTRAINT pk_agent_session PRIMARY KEY (id),
    CONSTRAINT uk_agent_session_external_id UNIQUE (owner_type, owner_id, external_id)
);

CREATE INDEX idx_agent_session_start_time ON agent_session (start_time);

-- com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSessionLink
CREATE TABLE agent_session_link
(
    -- BaseEntity
    id         UUID                        NOT NULL,
    creator    VARCHAR(255),
    created    TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    updated    TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    -- AgentSessionLink
    session_id UUID                        NOT NULL,
    type       VARCHAR(32)                 NOT NULL,
    url        VARCHAR(512),
    issue_id   UUID,

    CONSTRAINT pk_agent_session_link PRIMARY KEY (id),
    CONSTRAINT fk_agent_session_link_session FOREIGN KEY (session_id) REFERENCES agent_session (id),
    CONSTRAINT ck_agent_session_link_target CHECK ((url IS NULL) <> (issue_id IS NULL))
);

CREATE INDEX idx_agent_session_link_session ON agent_session_link (session_id);
CREATE INDEX idx_agent_session_link_url ON agent_session_link (url);
CREATE INDEX idx_agent_session_link_issue ON agent_session_link (issue_id);

-- com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSessionAclEntry
CREATE TABLE agent_session_acl
(
    -- BaseEntity
    id             UUID                        NOT NULL,
    creator        VARCHAR(255),
    created        TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    updated        TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    -- AclEntryBase
    principal_type VARCHAR(32)                 NOT NULL,
    principal_id   UUID                        NOT NULL,
    permission     VARCHAR(32)                 NOT NULL,
    -- AgentSessionAclEntry
    session_id     UUID                        NOT NULL,

    CONSTRAINT pk_agent_session_acl PRIMARY KEY (id),
    CONSTRAINT uk_agent_session_acl_principal UNIQUE (session_id, principal_type, principal_id),
    CONSTRAINT fk_agent_session_acl_session FOREIGN KEY (session_id) REFERENCES agent_session (id)
);

CREATE INDEX idx_agent_session_acl_principal ON agent_session_acl (principal_type, principal_id);
