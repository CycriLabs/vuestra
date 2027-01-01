package com.cycrilabs.vuestra.agentsessions.core.sessions.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkType;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * A link of a session, see {@link LinkTarget}, or the marker of one that a user has removed, see
 * {@link AgentSessionLinkOrigin}. A session has at most one row for each target.
 */
@Getter
@Setter
@Entity
@Table(name = "agent_session_link")
public class AgentSessionLink extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id",
            foreignKey = @ForeignKey(name = "fk_agent_session_link_session"))
    private AgentSession session;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AgentSessionLinkType type;
    @Column(length = 512)
    private String url;
    private UUID issueId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AgentSessionLinkOrigin origin;

    public LinkTarget target() {
        return new LinkTarget(type, url, issueId);
    }
}
