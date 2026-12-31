package com.cycrilabs.vuestra.agentsessions.core.sessions.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.envers.AuditOverride;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;

/**
 * An entry of the access control list of a session.
 */
@Getter
@Setter
@Entity
@Audited
@AuditOverride(forClass = AclEntryBase.class)
@Table(name = "agent_session_acl", uniqueConstraints = @UniqueConstraint(
        name = "uk_agent_session_acl_principal",
        columnNames = { "session_id", "principal_type", "principal_id" }))
public class AgentSessionAclEntry extends AclEntryBase {
    /**
     * Attribute name of {@link #session}, e.g. for Criteria queries.
     */
    public static final String SESSION = "session";

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id",
            foreignKey = @ForeignKey(name = "fk_agent_session_acl_session"))
    private AgentSession session;
}
