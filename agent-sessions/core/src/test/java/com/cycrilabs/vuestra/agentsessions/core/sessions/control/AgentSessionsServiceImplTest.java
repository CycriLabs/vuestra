package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import static com.cycrilabs.vuestra.agentsessions.core.sessions.control.Sessions.completed;
import static com.cycrilabs.vuestra.agentsessions.core.sessions.control.Sessions.pullRequest;
import static com.cycrilabs.vuestra.agentsessions.core.sessions.control.Sessions.vuestraIssue;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatus;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.TokenUsageDTO;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSessionLink;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.LinkTarget;

class AgentSessionsServiceImplTest {
    private static final Principal OWNER = Principal.person(UUID.randomUUID());
    private static final String PULL_REQUEST = "https://github.com/cycrilabs/vuestra/pull/";

    private final AgentSessionMapper mapper = new AgentSessionMapperImpl();

    @Test
    void aNewSessionIsPrivateToItsOwner() {
        final AgentSession session = store(completed());

        assertThat(session.getOwnership().owner()).isEqualTo(OWNER);
        assertThat(session.getVisibility()).isEqualTo(Visibility.PRIVATE);
        assertThat(session.getAclEntries()).isEmpty();
        assertThat(session.getExternalId()).isEqualTo("session-1");
        assertThat(session.getCreator()).isEqualTo("creator");
    }

    @Test
    void anUpdateKeepsOwnerVisibilityAndEntries() {
        final AgentSession session = store(completed());
        final Principal newOwner = Principal.organization(UUID.randomUUID());
        final Grant grant = new Grant(OWNER, Permission.MANAGE);
        session.setOwnership(new Ownership(newOwner));
        session.setVisibility(Visibility.AUTHENTICATED);
        session.addAclEntry(grant);

        AgentSessionsServiceImpl.replace(session, completed(), mapper);

        assertThat(session.getOwnership().owner()).isEqualTo(newOwner);
        assertThat(session.getVisibility()).isEqualTo(Visibility.AUTHENTICATED);
        assertThat(session.getAclEntries()).extracting(AclEntryBase::grant)
                .containsExactly(grant);
    }

    @Test
    void anUpdateReplacesTheMetadataCompletely() {
        final StoreAgentSessionDTO first = completed();
        first.setModel("model");
        first.setProjectSlug("vuestra");
        first.setHandoffSummary("# Goal");
        first.setParentExternalId("parent");
        first.setTokenUsage(new TokenUsageDTO());
        first.getTokenUsage().setInput(Long.valueOf(5));
        final AgentSession session = store(first);
        assertThat(session.getTokenUsage().getInput()).isEqualTo(5);

        final StoreAgentSessionDTO second = completed();
        second.setTitle("New title");
        second.setStatus(AgentSessionStatus.RUNNING);
        second.setEndTime(null);
        AgentSessionsServiceImpl.replace(session, second, mapper);

        assertThat(session.getTitle()).isEqualTo("New title");
        assertThat(session.getStatus()).isEqualTo(AgentSessionStatus.RUNNING);
        assertThat(session.getEndTime()).isNull();
        assertThat(session.getModel()).isNull();
        assertThat(session.getProjectSlug()).isNull();
        assertThat(session.getHandoffSummary()).isNull();
        assertThat(session.getParentExternalId()).isNull();
        assertThat(session.getTokenUsage()).isNull();
    }

    @Test
    void blankValuesCountAsMissing() {
        final StoreAgentSessionDTO payload = completed();
        payload.setToolVersion("");
        payload.setAgentRole(" ");
        payload.setProjectSlug(" ");
        payload.setRepository("\t");
        payload.setBranch("");
        payload.setModel("");
        payload.setHandoffSummary("\n");
        payload.setParentExternalId("");

        final AgentSession session = store(payload);

        assertThat(session).extracting(AgentSession::getToolVersion, AgentSession::getAgentRole,
                AgentSession::getProjectSlug, AgentSession::getRepository,
                AgentSession::getBranch, AgentSession::getModel, AgentSession::getHandoffSummary,
                AgentSession::getParentExternalId).containsOnlyNulls();
    }

    @Test
    void anUpdateReplacesTheLinksAndKeepsTheRowsOfThoseThatStay() {
        final UUID issue = UUID.randomUUID();
        final AgentSession session =
                store(completed(pullRequest(PULL_REQUEST + 1), pullRequest(PULL_REQUEST + 2)));
        final AgentSessionLink kept = session.getLinks().get(1);

        AgentSessionsServiceImpl.replace(session,
                completed(vuestraIssue(issue), pullRequest(PULL_REQUEST + "2/files")), mapper);

        assertThat(session.getLinks()).hasSize(2).contains(kept);
        assertThat(session.getLinks()).extracting(AgentSessionLink::getIssueId)
                .containsExactlyInAnyOrder(null, issue);
        assertThat(session.getLinks()).allSatisfy(
                link -> assertThat(link.getSession()).isSameAs(session));

        AgentSessionsServiceImpl.replace(session, completed(), mapper);
        assertThat(session.getLinks()).isEmpty();
    }

    @Test
    void theOwnerAndTheNormalizedLinksAreReturned() {
        final AgentSessionDTO dto =
                mapper.toDTO(store(completed(pullRequest(PULL_REQUEST + "1?w=1"))));

        assertThat(dto.getOwnerType()).isEqualTo(PrincipalType.PERSON);
        assertThat(dto.getOwnerId()).isEqualTo(OWNER.id());
        assertThat(dto.getStartTime()).isEqualTo(Sessions.START);
        assertThat(dto.getLinks()).extracting(AgentSessionLinkDTO::getUrl)
                .isEqualTo(List.of(PULL_REQUEST + 1));
    }

    @Test
    void linksRemovedByHandAreNotReturned() {
        final UUID removed = UUID.randomUUID();
        final UUID uploaded = UUID.randomUUID();
        final UUID manual = UUID.randomUUID();
        final AgentSession session =
                store(completed(vuestraIssue(removed), vuestraIssue(uploaded)));
        session.removeLink(LinkTarget.vuestraIssue(removed));
        session.addLink(LinkTarget.vuestraIssue(manual));

        assertThat(mapper.toDTO(session).getLinks()).extracting(AgentSessionLinkDTO::getIssueId)
                .containsExactly(uploaded, manual);

        AgentSessionsServiceImpl.replace(session, completed(vuestraIssue(removed)), mapper);
        assertThat(mapper.toDTO(session).getLinks()).extracting(AgentSessionLinkDTO::getIssueId)
                .containsExactly(manual);
    }

    @Test
    void anUploadAlwaysSetsTheUpdateTime() {
        final Instant before = Instant.parse("2026-12-30T10:00:00Z");
        final AgentSession session = store(completed());
        session.setUpdated(before);

        AgentSessionsServiceImpl.replace(session, completed(), mapper);

        assertThat(session.getUpdated()).isAfter(before);
    }

    @Test
    void onlyThoseWithAccessMayReadTheParent() {
        final UUID reader = UUID.randomUUID();
        final AgentSession parent = store(completed());

        assertThat(AgentSessionsServiceImpl.isReadable(parent, person(OWNER.id()))).isTrue();
        assertThat(AgentSessionsServiceImpl.isReadable(parent, person(reader))).isFalse();

        parent.addAclEntry(new Grant(Principal.person(reader), Permission.READ));
        assertThat(AgentSessionsServiceImpl.isReadable(parent, person(reader))).isTrue();
    }

    @Test
    void theMappingUsedByTheListLeavesOutTheParentId() {
        final StoreAgentSessionDTO payload = completed();
        payload.setParentExternalId("parent");

        final AgentSessionDTO dto = mapper.toDTO(store(payload));

        assertThat(dto.getParentExternalId()).isEqualTo("parent");
        assertThat(dto.getParentId()).isNull();
    }

    private static AccessContext person(final UUID id) {
        return AccessContext.of(id, List.of());
    }

    private AgentSession store(final StoreAgentSessionDTO payload) {
        final AgentSession session =
                AgentSession.create(OWNER, payload.getExternalId(), "creator");
        AgentSessionsServiceImpl.replace(session, payload, mapper);
        return session;
    }
}
