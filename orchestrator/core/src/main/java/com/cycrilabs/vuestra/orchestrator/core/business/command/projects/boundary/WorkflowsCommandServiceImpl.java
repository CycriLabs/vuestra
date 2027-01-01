package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.boundary;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.WorkflowsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.CreateWorkflowPayloadDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.CreateProjectWorkflowProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.DeleteWorkflowProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.UpdateWorkflowProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.shared.entity.SharedProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@RequestScoped
public class WorkflowsCommandServiceImpl implements WorkflowsCommandService {
    private final ProcessStarter processStarter;
    private final ProjectAccess projectAccess;

    @Override
    public ProcessResponseDTO<WorkflowDTO> create(
            final ProcessRequestDTO<CreateWorkflowPayloadDTO> payload,
            final RequestExecutionContext executionParams) {
        final String projectSlug = payload.getData().getProjectSlug();
        if (projectSlug != null && !projectSlug.isBlank()) {
            // the process attaches the workflow to the project
            projectAccess.requireProject(projectSlug, Permission.WRITE);
        }
        if (payload.getData().getWorkflow().isStandard()) {
            projectAccess.requireStandardWorkflows();
        }
        // HashMap instead of Map.ofEntries, as the project slug may be null
        final Map<String, Object> variables = new HashMap<>();
        variables.put(ProjectProcessConstants.PROJECT_SLUG, payload.getData().getProjectSlug());
        return processStarter.startProcess(CreateProjectWorkflowProcess.class, payload, variables);
    }

    @Override
    public ProcessResponseDTO<String> update(final UUID id,
            final ProcessRequestDTO<UpdateWorkflowDTO> payload) {
        projectAccess.requireWorkflow(id);
        if (Boolean.TRUE.equals(payload.getData().getStandard())) {
            projectAccess.requireStandardWorkflows();
        }
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(SharedProcessConstants.SYSTEM_IDENTIFIER, id)
        );
        return processStarter.startProcess(UpdateWorkflowProcess.class, payload, variables);
    }

    @Override
    public ProcessResponseDTO<String> delete(final UUID id) {
        projectAccess.requireWorkflow(id);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(SharedProcessConstants.SYSTEM_IDENTIFIER, id)
        );
        return processStarter.startProcess(DeleteWorkflowProcess.class, variables);
    }
}
