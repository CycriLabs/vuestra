package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectSprintsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.CompleteSprintProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.CreateSprintProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.DeleteSprintProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.StartSprintProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.UpdateSprintProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.sprints.entity.CompleteSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.CreateSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintCompletionDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.StartSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.UpdateSprintDTO;

@RequiredArgsConstructor
@RequestScoped
public class ProjectSprintsCommandServiceImpl implements ProjectSprintsCommandService {
    private final ProjectAccess projectAccess;
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<SprintDTO> create(final String projectSlug,
            final ProcessRequestDTO<CreateSprintDTO> request) {
        projectAccess.requireProject(projectSlug, Permission.WRITE);
        final Map<String, Object> variables =
                Map.of(ProjectProcessConstants.PROJECT_SLUG, projectSlug);
        return processStarter.startProcess(CreateSprintProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<Void> update(final String projectSlug, final UUID sprintId,
            final ProcessRequestDTO<UpdateSprintDTO> request) {
        projectAccess.requireProject(projectSlug, Permission.WRITE);
        return processStarter.startProcess(UpdateSprintProcess.class, request,
                sprintVariables(projectSlug, sprintId));
    }

    @Override
    public ProcessResponseDTO<Void> delete(final String projectSlug, final UUID sprintId) {
        projectAccess.requireProject(projectSlug, Permission.WRITE);
        return processStarter.startProcess(DeleteSprintProcess.class,
                sprintVariables(projectSlug, sprintId));
    }

    @Override
    public ProcessResponseDTO<SprintDTO> start(final String projectSlug, final UUID sprintId,
            final ProcessRequestDTO<StartSprintDTO> request) {
        projectAccess.requireProject(projectSlug, Permission.WRITE);
        return processStarter.startProcess(StartSprintProcess.class, request,
                sprintVariables(projectSlug, sprintId));
    }

    @Override
    public ProcessResponseDTO<SprintCompletionDTO> complete(final String projectSlug,
            final UUID sprintId, final ProcessRequestDTO<CompleteSprintDTO> request) {
        projectAccess.requireProject(projectSlug, Permission.WRITE);
        return processStarter.startProcess(CompleteSprintProcess.class, request,
                sprintVariables(projectSlug, sprintId));
    }

    private static Map<String, Object> sprintVariables(final String projectSlug,
            final UUID sprintId) {
        return Map.ofEntries(
                Map.entry(ProjectProcessConstants.PROJECT_SLUG, projectSlug),
                Map.entry(ProcessConstants.ENTITY_ID, sprintId)
        );
    }
}
