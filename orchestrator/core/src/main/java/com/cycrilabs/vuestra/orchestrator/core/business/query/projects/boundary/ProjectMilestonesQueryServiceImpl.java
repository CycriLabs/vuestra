package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectMilestonesQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.milestones.boundary.MilestonesService;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestonesRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectMilestonesQueryServiceImpl implements ProjectMilestonesQueryService {
    private final ProjectAccess projectAccess;
    private final MilestonesService service;

    @Override
    public ListDTO<MilestoneDTO> read(final String projectSlug,
            final MilestonesRequestDTO requestParams) {
        projectAccess.requireProject(projectSlug, Permission.READ);
        return service.read(projectSlug, requestParams);
    }

    @Override
    public MilestoneDTO read(final UUID milestoneId) throws DataNotFoundException {
        projectAccess.requireMilestone(milestoneId, Permission.READ);
        return service.read(milestoneId);
    }
}

