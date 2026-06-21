package com.cycrilabs.vuestra.projects.web.workflows.boundary;

import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.projects.api.workflows.boundary.WorkflowsService;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowTransitionDTO;
import com.cycrilabs.vuestra.projects.client.rest.workflows.boundary.WorkflowsResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@RequestScoped
public class WorkflowsResourceImpl implements WorkflowsResource {
    private final WorkflowsService controller;

    @Override
    public WorkflowDTO create(@NotNull final CreateWorkflowDTO workflow,
            final ExecutionParamDTO executionParams) {
        try {
            return controller.create(workflow);
        } catch (final DuplicateEntityKeyException | IllegalArgumentException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ListDTO<WorkflowDTO> read(@NotNull final ListRequestParamDTO queryParams) {
        return controller.read(PageRequestDTO.builder()
                .top(queryParams.getTop())
                .skip(queryParams.getSkip())
                .sort(queryParams.getSort()
                        .stream()
                        .map(sort -> SortRequestDTO.builder()
                                .field(sort.getField())
                                .order(sort.getOrder())
                                .build())
                        .collect(Collectors.toSet()))
                .build()
        );
    }

    @Override
    public WorkflowDTO read(@NotNull final UUID id) {
        try {
            return controller.read(id);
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
            return controller.getValidTransitions(id, stateId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
