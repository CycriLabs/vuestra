package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectMilestonesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.CreateMilestoneProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.DeleteMilestoneProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.UpdateMilestoneProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.shared.entity.SharedProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.milestones.entity.CreateMilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.UpdateMilestoneDTO;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@RequestScoped
public class ProjectMilestonesCommandServiceImpl implements ProjectMilestonesCommandService {
    private final ProjectAccess projectAccess;
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<MilestoneDTO> create(final String projectSlug,
            final ProcessRequestDTO<CreateMilestoneDTO> payload,
            final RequestExecutionContext executionParams) {
        projectAccess.requireProject(projectSlug, Permission.WRITE);
        final Map<String, Object> variables =
                Map.of(ProjectProcessConstants.PROJECT_SLUG, projectSlug);
        return processStarter.startProcess(CreateMilestoneProcess.class, payload, variables);
    }

    @Override
    public ProcessResponseDTO<String> update(final UUID milestoneId,
            final ProcessRequestDTO<UpdateMilestoneDTO> payload,
            final RequestExecutionContext executionParams) {
        projectAccess.requireMilestone(milestoneId, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(SharedProcessConstants.BUSINESS_IDENTIFIER, milestoneId)
        );
        return processStarter.startProcess(UpdateMilestoneProcess.class, payload, variables);
    }

    @Override
    public ProcessResponseDTO<String> delete(final UUID milestoneId) {
        projectAccess.requireMilestone(milestoneId, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(SharedProcessConstants.BUSINESS_IDENTIFIER, milestoneId)
        );
        return processStarter.startProcess(DeleteMilestoneProcess.class, variables);
    }
}

