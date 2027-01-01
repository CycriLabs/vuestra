package com.cycrilabs.vuestra.projects.web.workflows.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.projects.api.workflows.boundary.WorkflowsService;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.InvalidWorkflowException;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowTransitionDTO;
import com.cycrilabs.vuestra.projects.client.rest.workflows.boundary.WorkflowsResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@RequestScoped
public class WorkflowsResourceImpl implements WorkflowsResource {
    /**
     * The standalone resources know nothing about the user's person, organizations and
     * permissions, so they only see standard workflows and the ones of projects visible to all
     * authenticated users; the platform uses the orchestrator.
     */
    private static final AccessContext ACCESS_CONTEXT = AccessContext.of(null, List.of());
    private final WorkflowsService controller;

    @Override
    public WorkflowDTO create(@NotNull final CreateWorkflowDTO workflow,
            final ExecutionParamDTO executionParams) {
        try {
            return controller.create(workflow);
        } catch (final DuplicateEntityKeyException | InvalidWorkflowException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ListDTO<WorkflowDTO> read(@NotNull final ListRequestParamDTO queryParams) {
        return controller.read(ListRequestParamMapper.toPageRequest(queryParams), ACCESS_CONTEXT,
                false);
    }

    @Override
    public WorkflowDTO read(@NotNull final UUID id) {
        try {
            return controller.read(id, ACCESS_CONTEXT, false);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response update(@NotNull final UUID id, @NotNull final UpdateWorkflowDTO workflow) {
        try {
            controller.update(id, workflow);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidWorkflowException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public Response delete(@NotNull final UUID id) {
        try {
            controller.delete(id);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public ListDTO<WorkflowTransitionDTO> getValidTransitions(@NotNull final UUID id,
            @NotNull final UUID stateId) {
        try {
            return controller.getValidTransitions(id, stateId, ACCESS_CONTEXT, false);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
