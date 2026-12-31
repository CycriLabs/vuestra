package com.cycrilabs.vuestra.agentsessions.core.access.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.context.OrganizationMembership;
import com.cycrilabs.vuestra.acl.ext.control.InvalidAccessException;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.dto.TransferOwnershipDTO;
import com.cycrilabs.vuestra.acl.ext.dto.UpdateAccessDTO;
import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.agentsessions.core.sessions.boundary.AgentSessionsRepository;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

class AgentSessionAccessServiceImplTest {
    private static final UUID ME = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final UUID ORGANIZATION = UUID.randomUUID();
    private static final AccessContext CONTEXT = AccessContext.of(ME,
            List.of(new OrganizationMembership(ORGANIZATION, false, true)));

    private final AgentSession own = session(ME);
    private final AgentSession shared = session(OTHER);
    private final AgentSession hidden = session(OTHER);

    AgentSessionAccessServiceImplTest() {
        shared.addAclEntry(new Grant(Principal.person(ME), Permission.WRITE));
    }

    @Test
    void accessRequiresManage() {
        assertThatThrownBy(() -> service(shared).readAccess(shared.getId(), CONTEXT))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service(shared).updateAccess(shared.getId(),
                access(Visibility.AUTHENTICATED), CONTEXT))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service(shared).transferOwnership(shared.getId(),
                to(PrincipalType.PERSON, ME), CONTEXT))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(shared.getVisibility()).isEqualTo(Visibility.PRIVATE);
        assertThat(shared.getOwnership().owner()).isEqualTo(Principal.person(OTHER));
    }

    @Test
    void unreadableSessionsAreNotFound() {
        assertThatThrownBy(() -> service(hidden).readAccess(hidden.getId(), CONTEXT))
                .isInstanceOf(DataNotFoundException.class);
        assertThatThrownBy(() -> service(hidden).updateAccess(hidden.getId(),
                access(Visibility.AUTHENTICATED), CONTEXT))
                .isInstanceOf(DataNotFoundException.class);
        assertThatThrownBy(() -> service(hidden).transferOwnership(hidden.getId(),
                to(PrincipalType.PERSON, ME), CONTEXT))
                .isInstanceOf(DataNotFoundException.class);
    }

    @Test
    void visibilityAndEntriesAreReplaced() throws DataNotFoundException {
        own.addAclEntry(new Grant(Principal.person(UUID.randomUUID()), Permission.WRITE));

        final AccessDTO saved = service(own).updateAccess(own.getId(),
                access(Visibility.AUTHENTICATED,
                        new GrantDTO(PrincipalType.PERSON, OTHER, Permission.READ)), CONTEXT);

        assertThat(own.getVisibility()).isEqualTo(Visibility.AUTHENTICATED);
        assertThat(own.getAclEntries()).extracting(AclEntryBase::grant)
                .containsExactly(new Grant(Principal.person(OTHER), Permission.READ));
        assertThat(saved.getMyPermission()).isEqualTo(Permission.MANAGE);
    }

    @Test
    void anInvalidListChangesNothing() {
        final GrantDTO grant = new GrantDTO(PrincipalType.PERSON, OTHER, Permission.READ);

        assertThatThrownBy(() -> service(own).updateAccess(own.getId(),
                access(Visibility.AUTHENTICATED, grant, grant), CONTEXT))
                .isInstanceOf(InvalidAccessException.class);

        assertThat(own.getVisibility()).isEqualTo(Visibility.PRIVATE);
        assertThat(own.getAclEntries()).isEmpty();
    }

    @Test
    void thePreviousOwnerKeepsAnEntry() throws Exception {
        service(own).transferOwnership(own.getId(), to(PrincipalType.ORGANIZATION, ORGANIZATION),
                CONTEXT);

        assertThat(own.getOwnership().owner()).isEqualTo(Principal.organization(ORGANIZATION));
        assertThat(own.getAclEntries()).extracting(AclEntryBase::grant)
                .containsExactly(new Grant(Principal.person(ME), Permission.MANAGE));
    }

    @Test
    void transferringToTheOwnerChangesNothing() throws Exception {
        final Ownership ownership = own.getOwnership();

        // the owner has a session with this external ID: this one
        service(own, Principal.person(ME)).transferOwnership(own.getId(),
                to(PrincipalType.PERSON, ME), CONTEXT);

        assertThat(own.getOwnership()).isSameAs(ownership);
        assertThat(own.getAclEntries()).isEmpty();
    }

    @Test
    void theNewOwnerMustNotHaveASessionWithTheExternalId() {
        assertThatThrownBy(() -> service(own, Principal.person(OTHER)).transferOwnership(
                own.getId(), to(PrincipalType.PERSON, OTHER), CONTEXT))
                .isInstanceOf(DuplicateEntityKeyException.class)
                .hasMessage("The new owner already has a session with the external ID "
                        + "\"session-1\".");

        assertThat(own.getOwnership().owner()).isEqualTo(Principal.person(ME));
        assertThat(own.getAclEntries()).isEmpty();
    }

    @Test
    void theSessionsOfForeignOrganizationsAreNotRevealed() {
        final UUID foreign = UUID.randomUUID();

        assertThatThrownBy(() -> service(own, Principal.organization(foreign)).transferOwnership(
                own.getId(), to(PrincipalType.ORGANIZATION, foreign), CONTEXT))
                .isInstanceOf(DataNotFoundException.class);
    }

    private static UpdateAccessDTO access(final Visibility visibility,
            final GrantDTO... entries) {
        return new UpdateAccessDTO(visibility, List.of(entries));
    }

    private static TransferOwnershipDTO to(final PrincipalType type, final UUID id) {
        return new TransferOwnershipDTO(type, id);
    }

    private static AgentSession session(final UUID owner) {
        final AgentSession session =
                AgentSession.create(Principal.person(owner), "session-1", "creator");
        session.setId(UUID.randomUUID());
        return session;
    }

    /**
     * The service with a repository that only holds the session, while the given owners have
     * another one with the same external ID.
     */
    private static AgentSessionAccessServiceImpl service(final AgentSession session,
            final Principal... ownersOfTheExternalId) {
        return new AgentSessionAccessServiceImpl(new AgentSessionsRepository() {
            @Override
            public AgentSession findById(final UUID id) {
                return session;
            }

            @Override
            public AgentSession findByIdForUpdate(final UUID id) {
                return session;
            }

            @Override
            public String findExternalId(final UUID id) {
                return session.getExternalId();
            }

            @Override
            public void lock(final Principal owner, final String externalId) {
                // there is no database
            }

            @Override
            public boolean exists(final Principal owner, final String externalId) {
                return List.of(ownersOfTheExternalId).contains(owner);
            }
        });
    }
}
