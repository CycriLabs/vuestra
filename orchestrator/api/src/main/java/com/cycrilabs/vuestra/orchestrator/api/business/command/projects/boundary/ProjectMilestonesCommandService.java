package com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.CreateMilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.UpdateMilestoneDTO;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

public interface ProjectMilestonesCommandService {
    ProcessResponseDTO<MilestoneDTO> create(final String projectSlug,
            @NotNull @Valid final ProcessRequestDTO<CreateMilestoneDTO> payload,
            @Valid final RequestExecutionContext executionParams);

    ProcessResponseDTO<String> update(final UUID milestoneId,
            @NotNull @Valid final ProcessRequestDTO<UpdateMilestoneDTO> payload,
            final RequestExecutionContext executionParams
    );

    ProcessResponseDTO<String> delete(final UUID milestoneId);
}

