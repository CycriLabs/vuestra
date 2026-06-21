package com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.CreateProjectPayloadDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;

public interface ProjectsCommandService {
    ProcessResponseDTO<Void> create(
            @NotNull @Valid final ProcessRequestDTO<CreateProjectPayloadDTO> request);

    ProcessResponseDTO<String> update(final String slug,
            @NotNull @Valid final ProcessRequestDTO<UpdateProjectDTO> request);

    ProcessResponseDTO<String> delete(final String slug);
}
