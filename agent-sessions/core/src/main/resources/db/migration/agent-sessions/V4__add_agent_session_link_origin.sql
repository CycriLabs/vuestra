-- com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSessionLinkOrigin
-- Where a link comes from: UPLOAD, MANUAL or REMOVED. Nobody knows which of the existing links were
-- added by hand, so all of them count as uploaded.
ALTER TABLE agent_session_link
    ADD COLUMN origin VARCHAR(32) NOT NULL DEFAULT 'UPLOAD';
