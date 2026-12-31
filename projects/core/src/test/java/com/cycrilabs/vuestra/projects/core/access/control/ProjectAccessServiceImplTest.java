package com.cycrilabs.vuestra.projects.core.access.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.context.OrganizationMembership;
import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class ProjectAccessServiceImplTest {
    private static final UUID ME = UUID.randomUUID();
    private static final UUID ORGANIZATION = UUID.randomUUID();
    private static final AccessContext CONTEXT = AccessContext.of(ME,
            List.of(new OrganizationMembership(ORGANIZATION, false, true)));

    @Test
    void thePreviousOwnerKeepsAnEntry() throws DataNotFoundException {
        final Project project = ownedBy(Principal.person(ME));

        ProjectAccessServiceImpl.transfer(project, Principal.organization(ORGANIZATION), CONTEXT);

        assertThat(project.getOwnership().owner())
                .isEqualTo(Principal.organization(ORGANIZATION));
        assertThat(project.getAclEntries()).extracting(AclEntryBase::grant)
                .containsExactly(new Grant(Principal.person(ME), Permission.MANAGE));
    }

    @Test
    void anOrganizationAsPreviousOwnerKeepsItsExistingEntry() throws DataNotFoundException {
        final Project project = ownedBy(Principal.organization(ORGANIZATION));
        project.addAclEntry(new Grant(Principal.organization(ORGANIZATION), Permission.WRITE));

        ProjectAccessServiceImpl.transfer(project, Principal.person(ME), CONTEXT);

        assertThat(project.getAclEntries()).extracting(AclEntryBase::grant)
                .containsExactly(new Grant(Principal.organization(ORGANIZATION),
                        Permission.WRITE));
    }

    @Test
    void transferringToTheOwnerChangesNothing() throws DataNotFoundException {
        final Project project = ownedBy(Principal.person(ME));
        final Ownership ownership = project.getOwnership();

        ProjectAccessServiceImpl.transfer(project, Principal.person(ME), CONTEXT);

        assertThat(project.getOwnership()).isSameAs(ownership);
        assertThat(project.getAclEntries()).isEmpty();
    }

    private static Project ownedBy(final Principal owner) {
        final Project project = new Project();
        project.setOwnership(new Ownership(owner));
        return project;
    }
}
