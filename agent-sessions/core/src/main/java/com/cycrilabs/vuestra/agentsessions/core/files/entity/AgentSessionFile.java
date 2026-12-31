package com.cycrilabs.vuestra.agentsessions.core.files.entity;

import java.sql.Blob;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.cycrilabs.vuestra.agentsessions.api.files.entity.StoreAgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * A file of a session. The database deletes it with its session, and the large object of its
 * content with the row. A file never changes; uploading again replaces the rows.
 */
@Getter
@Setter
@Entity
@Table(name = "agent_session_file", uniqueConstraints = @UniqueConstraint(
        name = "uk_agent_session_file_name", columnNames = { "session_id", "name" }))
public class AgentSessionFile extends BaseEntity {
    /**
     * Name of the entity in messages.
     */
    public static final String NAME = "Agent session file";

    @OnDelete(action = OnDeleteAction.CASCADE)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", updatable = false,
            foreignKey = @ForeignKey(name = "fk_agent_session_file_session"))
    private AgentSession session;
    @Column(nullable = false, updatable = false,
            length = StoreAgentSessionFileDTO.MAX_NAME_LENGTH)
    private String name;
    @Column(nullable = false, updatable = false,
            length = StoreAgentSessionFileDTO.MAX_MIME_TYPE_LENGTH)
    private String mimeType;
    @Column(nullable = false, updatable = false)
    private long size;
    @Column(nullable = false, updatable = false, length = 64)
    private String sha256;
    @Lob
    @Column(nullable = false, updatable = false)
    private Blob content;
}
