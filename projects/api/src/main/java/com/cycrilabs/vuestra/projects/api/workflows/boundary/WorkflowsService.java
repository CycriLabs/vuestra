package com.cycrilabs.vuestra.projects.api.workflows.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.projects.api.access.boundary.ProjectAccessService;
import com.cycrilabs.vuestra.projects.api.permissions.ProjectsPermissions;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowTransitionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

/**
 * Workflows. Creating, changing and deleting workflows runs in process tasks; the orchestrator
 * checks the access with {@link ProjectAccessService} before it starts the process.
 * <p>
 * Reading requires a relation to the workflow: everyone may read a standard workflow, otherwise
 * {@link Permission#READ} on a project that uses it is required, or for a workflow that no project
 * uses, to be its creator. {@link ProjectsPermissions#WORKFLOWS_MANAGE} allows to read workflows
 * that several projects or none use, but not the workflow of a single project.
 */
public interface WorkflowsService {
    WorkflowDTO create(@NotNull CreateWorkflowDTO workflow) throws DuplicateEntityKeyException;

    /**
     * Read the workflows the user may read.
     *
     * @param managesWorkflows
     *         whether the user holds {@link ProjectsPermissions#WORKFLOWS_MANAGE}
     */
    ListDTO<WorkflowDTO> read(@NotNull PageRequestDTO requestParams,
            @NotNull AccessContext context, boolean managesWorkflows);

    /**
     * Read a workflow the user may read.
     *
     * @param managesWorkflows
     *         whether the user holds {@link ProjectsPermissions#WORKFLOWS_MANAGE}
     */
    WorkflowDTO read(@NotNull UUID id, @NotNull AccessContext context, boolean managesWorkflows)
            throws DataNotFoundException;

    void update(@NotNull UUID id, @NotNull UpdateWorkflowDTO workflow) throws DataNotFoundException;

    void delete(@NotNull UUID id) throws DataNotFoundException;

    /**
     * Read the transitions from a state of a workflow the user may read.
     *
     * @param managesWorkflows
     *         whether the user holds {@link ProjectsPermissions#WORKFLOWS_MANAGE}
     */
    ListDTO<WorkflowTransitionDTO> getValidTransitions(@NotNull UUID id, @NotNull UUID stateId,
            @NotNull AccessContext context, boolean managesWorkflows)
            throws DataNotFoundException;
}
