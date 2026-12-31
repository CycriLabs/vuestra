package com.cycrilabs.vuestra.orchestrator.web.business.command.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.WorkflowsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.CreateWorkflowPayloadDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.WorkflowsCommandResource;
import com.cycrilabs.vuestra.projects.api.workflows.entity.InvalidWorkflowException;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@RequestScoped
public class WorkflowsCommandResourceImpl implements WorkflowsCommandResource {
    private final WorkflowsCommandService service;

    @Override
    public ProcessResponseDTO<WorkflowDTO> create(
            final ProcessRequestDTO<CreateWorkflowPayloadDTO> payload,
            final ExecutionParamDTO executionParams) {
        // TODO
        return service.create(payload, RequestExecutionContext.builder().build());
    }

    @Override
    public ProcessResponseDTO<String> update(final UUID id,
            final ProcessRequestDTO<UpdateWorkflowDTO> payload) {
        try {
            return service.update(id, payload);
        } catch (final InvalidWorkflowException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ProcessResponseDTO<String> delete(final UUID id) {
        return service.delete(id);
    }
}
