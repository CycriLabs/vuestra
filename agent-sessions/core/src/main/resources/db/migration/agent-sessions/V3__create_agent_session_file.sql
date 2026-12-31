-- Files of agent sessions.

-- com.cycrilabs.vuestra.agentsessions.core.files.entity.AgentSessionFile
-- 'content' is a @Lob Blob, which Hibernate maps to a PostgreSQL large object (oid).
CREATE TABLE agent_session_file
(
    -- BaseEntity
    id         UUID                        NOT NULL,
    creator    VARCHAR(255),
    created    TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    updated    TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    -- AgentSessionFile
    session_id UUID                        NOT NULL,
    name       VARCHAR(512)                NOT NULL,
    mime_type  VARCHAR(255)                NOT NULL,
    size       BIGINT                      NOT NULL,
    sha256     VARCHAR(64)                 NOT NULL,
    content    OID                         NOT NULL,

    CONSTRAINT pk_agent_session_file PRIMARY KEY (id),
    CONSTRAINT uk_agent_session_file_name UNIQUE (session_id, name),
    CONSTRAINT fk_agent_session_file_session FOREIGN KEY (session_id) REFERENCES agent_session (id)
        ON DELETE CASCADE
);

-- PostgreSQL keeps a large object when the row that refers to it is deleted, and so does Hibernate.
-- The trigger removes it, also if the row is deleted together with its session.
CREATE FUNCTION unlink_agent_session_file_content() RETURNS TRIGGER
    LANGUAGE plpgsql AS
$$
BEGIN
    PERFORM lo_unlink(OLD.content);
    RETURN NULL;
END;
$$;

CREATE TRIGGER trg_agent_session_file_unlink_content
    AFTER DELETE
    ON agent_session_file
    FOR EACH ROW
EXECUTE FUNCTION unlink_agent_session_file_content();
