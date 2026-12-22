package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.context.OrganizationMembership;
import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.projects.api.projects.entity.CreateProjectDTO;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

class ProjectAccessDefaultsTest {
    private static final UUID PERSON = UUID.randomUUID();
    private static final UUID ORGANIZATION = UUID.randomUUID();
    private static final AccessContext CONTEXT = AccessContext.of(PERSON,
            List.of(new OrganizationMembership(ORGANIZATION, false, true)));

    @Test
    void theCurrentPersonOwnsAPrivateProjectByDefault() {
        final CreateProjectDTO project = new CreateProjectDTO();
        // values sent by clients are replaced
        project.setOwnerType(PrincipalType.ORGANIZATION);
        project.setOwnerId(UUID.randomUUID());
        project.setEntries(
                List.of(new GrantDTO(PrincipalType.PERSON, UUID.randomUUID(), Permission.MANAGE)));

        ProjectAccessDefaults.apply(project, CONTEXT);

        assertThat(project.getOwnerType()).isEqualTo(PrincipalType.PERSON);
        assertThat(project.getOwnerId()).isEqualTo(PERSON);
        assertThat(project.getVisibility()).isEqualTo(Visibility.PRIVATE);
        assertThat(project.getEntries()).isEmpty();
    }

    @Test
    void organizationsGetWriteAndTheCreatorManage() {
        final CreateProjectDTO project = new CreateProjectDTO();
        project.setOrganizationId(ORGANIZATION);
        project.setVisibility(Visibility.AUTHENTICATED);

        ProjectAccessDefaults.apply(project, CONTEXT);

        assertThat(project.getOwnerType()).isEqualTo(PrincipalType.ORGANIZATION);
        assertThat(project.getOwnerId()).isEqualTo(ORGANIZATION);
        assertThat(project.getVisibility()).isEqualTo(Visibility.AUTHENTICATED);
        assertThat(project.getEntries()).extracting(GrantDTO::toGrant).containsExactly(
                new Grant(Principal.organization(ORGANIZATION), Permission.WRITE),
                new Grant(Principal.person(PERSON), Permission.MANAGE));
    }

    @Test
    void foreignOrganizationsAreNotFound() {
        final CreateProjectDTO project = new CreateProjectDTO();
        project.setOrganizationId(UUID.randomUUID());

        assertThatThrownBy(() -> ProjectAccessDefaults.apply(project, CONTEXT))
                .isInstanceOf(NoSuchEntityException.class);
    }
}
