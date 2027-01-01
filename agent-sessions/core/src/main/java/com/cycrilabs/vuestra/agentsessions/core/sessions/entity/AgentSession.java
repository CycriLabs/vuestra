package com.cycrilabs.vuestra.agentsessions.core.sessions.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.envers.Audited;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.acl.ext.entity.AccessControlled;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatus;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * A session of an AI agent, unique by owner and external ID.
 */
@Getter
@Setter
@Entity
@Table(name = "agent_session", uniqueConstraints = @UniqueConstraint(
        name = "uk_agent_session_external_id",
        columnNames = { "owner_type", "owner_id", "external_id" }))
public class AgentSession extends BaseEntity implements AccessControlled {
    /**
     * Name of the entity in messages.
     */
    public static final String NAME = "Agent session";

    @Column(nullable = false, updatable = false)
    private String externalId;
    @Column(nullable = false)
    private String tool;
    private String toolVersion;
    private String agentRole;
    @Column(nullable = false, length = StoreAgentSessionDTO.MAX_TITLE_LENGTH)
    private String title;
    /**
     * Slug of the project; projects keep their slug.
     */
    private String projectSlug;
    private String repository;
    private String branch;
    @Column(nullable = false)
    private Instant startTime;
    private Instant endTime;
    private String model;
    @Embedded
    private TokenUsage tokenUsage;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AgentSessionStatus status;
    /**
     * The summary the agent writes at the end for whoever continues the work: goal, decisions,
     * state and open points, as Markdown. It is not the transcript; the complete session is stored
     * as files of the session, see {@code AgentSessionFile}.
     */
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String handoffSummary;
    /**
     * External ID of the parent among the sessions of the same owner; there may be no such
     * session.
     */
    private String parentExternalId;
    /**
     * All rows, also the markers of removed links; see {@link AgentSessionLinkOrigin#isVisible()}.
     */
    @BatchSize(size = 50)
    @OrderBy("type, url, issueId")
    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AgentSessionLink> links = new ArrayList<>();
    @Audited
    @Embedded
    private Ownership ownership;
    @Audited
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Visibility visibility;
    @BatchSize(size = 50)
    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AgentSessionAclEntry> aclEntries = new ArrayList<>();

    /**
     * A new session without metadata, private to its owner.
     */
    public static AgentSession create(final Principal owner, final String externalId,
            final String creator) {
        final AgentSession session = new AgentSession();
        session.setOwnership(new Ownership(owner));
        session.setVisibility(Visibility.PRIVATE);
        session.setExternalId(externalId);
        session.setCreator(creator);
        return session;
    }

    /**
     * Replace the links that came from uploads; those that stay keep their rows. Links that users
     * have added or removed by hand do not change.
     */
    public void replaceUploadedLinks(final Collection<LinkTarget> targets) {
        final Set<LinkTarget> missing = new LinkedHashSet<>(targets);
        links.removeIf(link -> !missing.remove(link.target())
                && link.getOrigin() == AgentSessionLinkOrigin.UPLOAD);
        missing.forEach(target -> createLink(target, AgentSessionLinkOrigin.UPLOAD));
    }

    /**
     * Add a link by hand, so that uploads no longer change it; all others stay.
     *
     * @return whether the visible links have changed
     */
    public boolean addLink(final LinkTarget target) {
        final Optional<AgentSessionLink> stored = findLink(target);
        if (stored.isEmpty()) {
            createLink(target, AgentSessionLinkOrigin.MANUAL);
            return true;
        }
        final boolean wasVisible = stored.get().getOrigin().isVisible();
        stored.get().setOrigin(AgentSessionLinkOrigin.MANUAL);
        return !wasVisible;
    }

    /**
     * Remove a link by hand, so that uploads do not bring it back; all others stay.
     *
     * @return whether the visible links have changed
     */
    public boolean removeLink(final LinkTarget target) {
        final Optional<AgentSessionLink> visible = findLink(target)
                .filter(link -> link.getOrigin().isVisible());
        visible.ifPresent(link -> link.setOrigin(AgentSessionLinkOrigin.REMOVED));
        return visible.isPresent();
    }

    private Optional<AgentSessionLink> findLink(final LinkTarget target) {
        return links.stream().filter(link -> target.equals(link.target())).findFirst();
    }

    private void createLink(final LinkTarget target, final AgentSessionLinkOrigin origin) {
        final AgentSessionLink link = new AgentSessionLink();
        link.setSession(this);
        link.setType(target.type());
        link.setUrl(target.url());
        link.setIssueId(target.issueId());
        link.setOrigin(origin);
        links.add(link);
    }

    /**
     * Add an ACL entry with the principal and permission of the grant.
     */
    public void addAclEntry(final Grant grant) {
        final AgentSessionAclEntry entry = new AgentSessionAclEntry();
        entry.apply(grant);
        entry.setSession(this);
        aclEntries.add(entry);
    }
}
