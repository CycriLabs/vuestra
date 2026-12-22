package com.cycrilabs.vuestra.projects.core.projects.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.projects.api.projects.entity.CreateProjectDTO;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.projects.entity.ProjectAclEntry;

class ProjectsServiceImplTest {
    private static final UUID PERSON = UUID.randomUUID();
    private static final UUID ORGANIZATION = UUID.randomUUID();

    @Test
    void newProjectsGetOwnerVisibilityAndEntriesOfTheRequest() {
        final CreateProjectDTO dto = new CreateProjectDTO();
        dto.setOwnerType(PrincipalType.ORGANIZATION);
        dto.setOwnerId(ORGANIZATION);
        dto.setVisibility(Visibility.AUTHENTICATED);
        dto.setEntries(List.of(
                new GrantDTO(PrincipalType.ORGANIZATION, ORGANIZATION, Permission.WRITE),
                new GrantDTO(PrincipalType.PERSON, PERSON, Permission.MANAGE)));
        final Project project = new Project();

        ProjectsServiceImpl.applyAccess(project, dto);

        assertThat(project.getOwnership().owner()).isEqualTo(Principal.organization(ORGANIZATION));
        assertThat(project.getVisibility()).isEqualTo(Visibility.AUTHENTICATED);
        assertThat(project.getAclEntries()).extracting(ProjectAclEntry::grant).containsExactly(
                new Grant(Principal.organization(ORGANIZATION), Permission.WRITE),
                new Grant(Principal.person(PERSON), Permission.MANAGE));
        assertThat(project.getAclEntries()).allMatch(entry -> entry.getProject() == project);
    }

    @Test
    void newProjectsArePrivateByDefault() {
        final CreateProjectDTO dto = new CreateProjectDTO();
        dto.setOwnerType(PrincipalType.PERSON);
        dto.setOwnerId(PERSON);
        final Project project = new Project();

        ProjectsServiceImpl.applyAccess(project, dto);

        assertThat(project.getOwnership().owner()).isEqualTo(Principal.person(PERSON));
        assertThat(project.getVisibility()).isEqualTo(Visibility.PRIVATE);
        assertThat(project.getAclEntries()).isEmpty();
    }

    @Test
    void projectsWithoutOwnerInTheRequestHaveNone() {
        final Project project = new Project();

        ProjectsServiceImpl.applyAccess(project, new CreateProjectDTO());

        assertThat(project.getOwnership()).isNull();
    }
}
