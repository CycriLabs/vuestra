package com.cycrilabs.vuestra.orchestrator.web.business.command.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectMilestonesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.projects.boundary.ProjectMilestonesCommandResource;
import com.cycrilabs.vuestra.projects.api.milestones.entity.CreateMilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.UpdateMilestoneDTO;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@RequestScoped
public class ProjectMilestonesCommandResourceImpl implements ProjectMilestonesCommandResource {
    private final ProjectMilestonesCommandService service;

    @Override
    public ProcessResponseDTO<MilestoneDTO> create(final String projectSlug,
            final ProcessRequestDTO<CreateMilestoneDTO> payload,
            final ExecutionParamDTO executionParams) {
        // TODO
        return service.create(projectSlug, payload, RequestExecutionContext.builder().build());
    }

    @Override
    public ProcessResponseDTO<String> update(final UUID milestoneId,
            final ProcessRequestDTO<UpdateMilestoneDTO> payload,
            final ExecutionParamDTO executionParams) {
        // TODO
        return service.update(milestoneId, payload, RequestExecutionContext.builder().build());
    }

    @Override
    public ProcessResponseDTO<String> delete(final UUID milestoneId) {
        return service.delete(milestoneId);
    }
}

