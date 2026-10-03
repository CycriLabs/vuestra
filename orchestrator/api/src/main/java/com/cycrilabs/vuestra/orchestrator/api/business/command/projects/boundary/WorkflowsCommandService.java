package com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.CreateWorkflowPayloadDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

public interface WorkflowsCommandService {
    ProcessResponseDTO<WorkflowDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateWorkflowPayloadDTO> payload,
            final RequestExecutionContext executionParams
    );

    ProcessResponseDTO<String> update(
            final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateWorkflowDTO> payload
    );

    ProcessResponseDTO<String> delete(final UUID id);
}
