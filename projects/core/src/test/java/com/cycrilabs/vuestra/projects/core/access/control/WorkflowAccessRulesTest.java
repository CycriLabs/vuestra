package com.cycrilabs.vuestra.projects.core.access.control;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class WorkflowAccessRulesTest {
    private static final UUID ME = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final AccessContext CONTEXT = AccessContext.of(ME, List.of());

    private final Workflow workflow = new Workflow();

    @BeforeEach
    void setUp() {
        workflow.setId(UUID.randomUUID());
        workflow.setCreator(OTHER.toString());
    }

    @ParameterizedTest
    @EnumSource(names = { "WRITE", "MANAGE" })
    void theWorkflowOfOneProjectRequiresWriteOnIt(final Permission permission) {
        assertAllowed(false, projectWith(permission));
    }

    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void theWorkflowOfOneProjectIsDeniedForReaders(final boolean managesWorkflows) {
        assertThatThrownBy(() -> require(managesWorkflows, projectWith(Permission.READ)))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Workflow \"%s\" requires the permission WRITE; you have READ.",
                        workflow.getId());
    }

    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void theWorkflowOfOneProjectIsNotFoundWithoutAccessToTheProject(
            final boolean managesWorkflows) {
        workflow.setCreator(ME.toString());

        assertNotFound(managesWorkflows, projectOf(OTHER));
    }

    @Test
    void aSharedWorkflowIsDeniedEvenWithAccessToAllProjects() {
        assertRequiresPermission(projectOf(ME), projectOf(ME));
    }

    @Test
    void aSharedWorkflowIsDeniedWithoutNamingTheProjects() {
        assertRequiresPermission(projectOf(ME), projectOf(OTHER));
        assertRequiresPermission(projectOf(OTHER), projectWith(Permission.READ));
    }

    @Test
    void aSharedWorkflowIsNotFoundWithoutAccessToAnyProject() {
        assertNotFound(false, projectOf(OTHER), projectOf(OTHER));
    }

    @Test
    void aSharedWorkflowCanBeManagedWithoutAccessToItsProjects() {
        assertAllowed(true, projectOf(OTHER), projectOf(OTHER));
    }

    @Test
    void anUnusedWorkflowBelongsToItsCreator() {
        assertNotFound(false);
        assertAllowed(true);

        workflow.setCreator(ME.toString());
        assertAllowed(false);
    }

    @Test
    void anUnusedWorkflowWithoutCreatorIsNotFoundForUsersWithoutPerson() {
        workflow.setCreator(null);

        assertThatThrownBy(() -> WorkflowAccessRules.requireChange(workflow, List.of(),
                AccessContext.of(null, List.of()), false))
                .isInstanceOf(DataNotFoundException.class);
    }

    @Test
    void aStandardWorkflowRequiresThePermissionHoweverItIsUsed() {
        workflow.setStandard(true);
        workflow.setCreator(ME.toString());

        assertRequiresPermission();
        assertRequiresPermission(projectOf(ME));
        assertRequiresPermission(projectOf(OTHER));
        assertRequiresPermission(projectOf(OTHER), projectOf(OTHER));

        assertAllowed(true);
        assertAllowed(true, projectOf(OTHER));
        assertAllowed(true, projectOf(OTHER), projectOf(OTHER));
    }

    private void assertAllowed(final boolean managesWorkflows, final Project... projects) {
        assertThatCode(() -> require(managesWorkflows, projects)).doesNotThrowAnyException();
    }

    private void assertNotFound(final boolean managesWorkflows, final Project... projects) {
        assertThatThrownBy(() -> require(managesWorkflows, projects))
                .isInstanceOf(DataNotFoundException.class)
                .hasMessage("Workflow \"%s\" not found.", workflow.getId());
    }

    private void assertRequiresPermission(final Project... projects) {
        assertThatThrownBy(() -> require(false, projects))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Workflow \"%s\" requires the permission workflows.manage.",
                        workflow.getId());
    }

    private void require(final boolean managesWorkflows, final Project... projects)
            throws DataNotFoundException {
        WorkflowAccessRules.requireChange(workflow, List.of(projects), CONTEXT, managesWorkflows);
    }

    private static Project projectOf(final UUID owner) {
        final Project project = new Project();
        project.setOwnership(new Ownership(Principal.person(owner)));
        project.setVisibility(Visibility.PRIVATE);
        return project;
    }

    private static Project projectWith(final Permission permission) {
        final Project project = projectOf(OTHER);
        project.addAclEntry(new Grant(Principal.person(ME), permission));
        return project;
    }
}
