package com.cycrilabs.vuestra.orchestrator.web.business.command.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectSprintsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectSprintsCommandResource;
import com.cycrilabs.vuestra.projects.api.sprints.entity.CompleteSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.CreateSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintCompletionDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.StartSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.UpdateSprintDTO;

@RequiredArgsConstructor
@RequestScoped
public class ProjectSprintsCommandResourceImpl implements ProjectSprintsCommandResource {
    private final ProjectSprintsCommandService service;

    @Override
    public ProcessResponseDTO<SprintDTO> create(final String projectSlug,
            final ProcessRequestDTO<CreateSprintDTO> request) {
        return service.create(projectSlug, request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final String projectSlug, final UUID sprintId,
            final ProcessRequestDTO<UpdateSprintDTO> request) {
        return service.update(projectSlug, sprintId, request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final String projectSlug, final UUID sprintId) {
        return service.delete(projectSlug, sprintId);
    }

    @Override
    public ProcessResponseDTO<SprintDTO> start(final String projectSlug, final UUID sprintId,
            final ProcessRequestDTO<StartSprintDTO> request) {
        return service.start(projectSlug, sprintId, request);
    }

    @Override
    public ProcessResponseDTO<SprintCompletionDTO> complete(final String projectSlug,
            final UUID sprintId, final ProcessRequestDTO<CompleteSprintDTO> request) {
        return service.complete(projectSlug, sprintId, request);
    }
}
