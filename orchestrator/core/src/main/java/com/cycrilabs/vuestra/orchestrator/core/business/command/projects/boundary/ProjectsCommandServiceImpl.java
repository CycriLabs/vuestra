package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.boundary;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.CreateProjectPayloadDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.CreateProjectProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.DeleteProjectProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.UpdateProjectProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;

@RequiredArgsConstructor
@RequestScoped
public class ProjectsCommandServiceImpl implements ProjectsCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<Void> create(
            final ProcessRequestDTO<CreateProjectPayloadDTO> request) {
        return processStarter.startProcess(CreateProjectProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<String> update(final String slug,
            final ProcessRequestDTO<UpdateProjectDTO> request) {
        final Map<String, Object> variables = Map.of(ProjectProcessConstants.PROJECT_SLUG, slug);
        return processStarter.startProcess(UpdateProjectProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<String> delete(final String slug) {
        final Map<String, Object> variables = Map.of(ProjectProcessConstants.PROJECT_SLUG, slug);
        return processStarter.startProcess(DeleteProjectProcess.class, variables);
    }
}
