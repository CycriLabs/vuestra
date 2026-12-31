-- Audit of the access of agent sessions.

-- Envers revision table
-- (com.cycrilabs.vuestra.agentsessions.core.audit.entity.RevisionInfo extends RevisionMapping).
CREATE SEQUENCE revision_info_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE revision_info
(
    id        INTEGER NOT NULL,
    timestamp BIGINT  NOT NULL,
    modifier  VARCHAR(255),

    CONSTRAINT pk_revision_info PRIMARY KEY (id)
);

-- Envers audit tables. 'revend' is written by the ValidityAuditStrategy; the columns of BaseEntity
-- are not audited.

-- com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession, only #ownership and
-- #visibility
CREATE TABLE agent_session_aud
(
    id         UUID    NOT NULL,
    rev        INTEGER NOT NULL,
    revtype    SMALLINT,
    revend     INTEGER,
    owner_type VARCHAR(32),
    owner_id   UUID,
    visibility VARCHAR(32),

    CONSTRAINT pk_agent_session_aud PRIMARY KEY (rev, id),
    CONSTRAINT fk_agent_session_aud_revision FOREIGN KEY (rev) REFERENCES revision_info (id),
    CONSTRAINT fk_agent_session_aud_revend FOREIGN KEY (revend) REFERENCES revision_info (id)
);
CREATE INDEX idx_agent_session_aud_revend
    ON agent_session_aud (revend);

-- com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSessionAclEntry
CREATE TABLE agent_session_acl_aud
(
    id             UUID    NOT NULL,
    rev            INTEGER NOT NULL,
    revtype        SMALLINT,
    revend         INTEGER,
    principal_type VARCHAR(32),
    principal_id   UUID,
    permission     VARCHAR(32),
    session_id     UUID,

    CONSTRAINT pk_agent_session_acl_aud PRIMARY KEY (rev, id),
    CONSTRAINT fk_agent_session_acl_aud_revision FOREIGN KEY (rev) REFERENCES revision_info (id),
    CONSTRAINT fk_agent_session_acl_aud_revend FOREIGN KEY (revend) REFERENCES revision_info (id)
);
CREATE INDEX idx_agent_session_acl_aud_revend
    ON agent_session_acl_aud (revend);
CREATE INDEX idx_agent_session_acl_aud_session_id
    ON agent_session_acl_aud (session_id);

-- The ValidityAuditStrategy ends the previous revision of a changed row and fails if there is
-- none, so existing sessions and entries start with one.
INSERT INTO revision_info (id, timestamp)
SELECT nextval('revision_info_seq'), CAST(EXTRACT(EPOCH FROM now()) * 1000 AS BIGINT)
WHERE EXISTS (SELECT 1 FROM agent_session);
INSERT INTO agent_session_aud (id, rev, revtype, owner_type, owner_id, visibility)
SELECT id, currval('revision_info_seq'), 0, owner_type, owner_id, visibility
FROM agent_session;
INSERT INTO agent_session_acl_aud (id, rev, revtype, principal_type, principal_id, permission,
                                   session_id)
SELECT id, currval('revision_info_seq'), 0, principal_type, principal_id, permission, session_id
FROM agent_session_acl;
