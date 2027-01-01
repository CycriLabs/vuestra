package com.cycrilabs.vuestra.projects.core.access.control;

import static org.assertj.core.api.Assertions.assertThat;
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

    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void everyoneMayAttachAStandardWorkflowHoweverItIsUsed(final boolean managesWorkflows) {
        workflow.setStandard(true);

        assertAttachable(managesWorkflows);
        assertAttachable(managesWorkflows, projectOf(OTHER));
        assertAttachable(managesWorkflows, projectOf(OTHER), projectOf(OTHER));
    }

    @Test
    void attachingTheWorkflowOfOneProjectRequiresWriteOnIt() {
        assertAttachable(false, projectWith(Permission.WRITE));
        assertAttachDenied(false, projectWith(Permission.READ));
        assertAttachDenied(true, projectWith(Permission.READ));
        assertAttachNotFound(false, projectOf(OTHER));
        assertAttachNotFound(true, projectOf(OTHER));
    }

    @Test
    void attachingASharedWorkflowRequiresThePermission() {
        assertAttachable(true, projectOf(OTHER), projectOf(OTHER));
        assertAttachDenied(false, projectOf(ME), projectOf(ME));
        assertAttachDenied(false, projectOf(OTHER), projectWith(Permission.READ));
        assertAttachNotFound(false, projectOf(OTHER), projectOf(OTHER));
    }

    @Test
    void anUnusedWorkflowCanBeAttachedByItsCreatorOrWithThePermission() {
        assertAttachNotFound(false);
        assertAttachable(true);

        workflow.setCreator(ME.toString());
        assertAttachable(false);
    }

    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void everyoneMayReadAStandardWorkflowHoweverItIsUsed(final boolean managesWorkflows) {
        workflow.setStandard(true);

        assertReadable(managesWorkflows);
        assertReadable(managesWorkflows, projectOf(OTHER));
        assertReadable(managesWorkflows, projectOf(OTHER), projectOf(OTHER));
    }

    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void readingTheWorkflowOfOneProjectRequiresReadOnIt(final boolean managesWorkflows) {
        workflow.setCreator(ME.toString());

        assertReadable(managesWorkflows, projectWith(Permission.READ));
        assertNotReadable(managesWorkflows, projectOf(OTHER));
    }

    @Test
    void readingASharedWorkflowRequiresReadOnOneProjectOrThePermission() {
        assertReadable(false, projectOf(OTHER), projectWith(Permission.READ));
        assertReadable(true, projectOf(OTHER), projectOf(OTHER));
        assertNotReadable(false, projectOf(OTHER), projectOf(OTHER));
    }

    @Test
    void theCreatorMayNotReadASharedWorkflowOfForeignProjects() {
        workflow.setCreator(ME.toString());

        assertNotReadable(false, projectOf(OTHER), projectOf(OTHER));
    }

    @Test
    void anUnusedWorkflowCanBeReadByItsCreatorOrWithThePermission() {
        assertNotReadable(false);
        assertReadable(true);

        workflow.setCreator(ME.toString());
        assertReadable(false);
    }

    private void assertReadable(final boolean managesWorkflows, final Project... projects) {
        assertThatCode(() -> requireRead(managesWorkflows, projects)).doesNotThrowAnyException();
    }

    private void assertNotReadable(final boolean managesWorkflows, final Project... projects) {
        assertThatThrownBy(() -> requireRead(managesWorkflows, projects))
                .isInstanceOf(DataNotFoundException.class)
                .hasMessage("Workflow \"%s\" not found.", workflow.getId());
    }

    private void requireRead(final boolean managesWorkflows, final Project... projects)
            throws DataNotFoundException {
        WorkflowAccessRules.requireRead(workflow, List.of(projects), CONTEXT, managesWorkflows);
    }

    private boolean isAttachable(final boolean managesWorkflows, final Project... projects) {
        return WorkflowAccessRules.isAttachable(workflow, List.of(projects), CONTEXT,
                managesWorkflows);
    }

    private void assertAttachable(final boolean managesWorkflows, final Project... projects) {
        assertThat(isAttachable(managesWorkflows, projects)).isTrue();
        assertThatCode(() -> requireAttach(managesWorkflows, projects)).doesNotThrowAnyException();
    }

    private void assertAttachDenied(final boolean managesWorkflows, final Project... projects) {
        assertThat(isAttachable(managesWorkflows, projects)).isFalse();
        assertThatThrownBy(() -> requireAttach(managesWorkflows, projects))
                .isInstanceOf(AccessDeniedException.class);
    }

    private void assertAttachNotFound(final boolean managesWorkflows, final Project... projects) {
        assertThat(isAttachable(managesWorkflows, projects)).isFalse();
        assertThatThrownBy(() -> requireAttach(managesWorkflows, projects))
                .isInstanceOf(DataNotFoundException.class)
                .hasMessage("Workflow \"%s\" not found.", workflow.getId());
    }

    private void requireAttach(final boolean managesWorkflows, final Project... projects)
            throws DataNotFoundException {
        WorkflowAccessRules.requireAttach(workflow, List.of(projects), CONTEXT, managesWorkflows);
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
