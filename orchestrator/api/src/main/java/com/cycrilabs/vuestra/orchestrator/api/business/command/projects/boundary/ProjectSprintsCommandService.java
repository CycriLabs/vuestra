package com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.CompleteSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.CreateSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintCompletionDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.StartSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.UpdateSprintDTO;

public interface ProjectSprintsCommandService {
    ProcessResponseDTO<SprintDTO> create(@NotNull final String projectSlug,
            @NotNull @Valid final ProcessRequestDTO<CreateSprintDTO> request);

    ProcessResponseDTO<Void> update(@NotNull final String projectSlug,
            @NotNull final UUID sprintId,
            @NotNull @Valid final ProcessRequestDTO<UpdateSprintDTO> request);

    ProcessResponseDTO<Void> delete(@NotNull final String projectSlug,
            @NotNull final UUID sprintId);

    ProcessResponseDTO<SprintDTO> start(@NotNull final String projectSlug,
            @NotNull final UUID sprintId,
            @NotNull @Valid final ProcessRequestDTO<StartSprintDTO> request);

    ProcessResponseDTO<SprintCompletionDTO> complete(@NotNull final String projectSlug,
            @NotNull final UUID sprintId,
            @NotNull @Valid final ProcessRequestDTO<CompleteSprintDTO> request);
}
