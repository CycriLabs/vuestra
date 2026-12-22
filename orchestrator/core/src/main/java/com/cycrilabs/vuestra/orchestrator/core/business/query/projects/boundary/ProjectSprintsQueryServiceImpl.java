package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectSprintsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.sprints.boundary.ProjectSprintsService;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectSprintsQueryServiceImpl implements ProjectSprintsQueryService {
    private final ProjectAccess projectAccess;
    private final ProjectSprintsService service;

    @Override
    public ListDTO<SprintDTO> read(final String projectSlug,
            final SprintsRequestDTO requestParams) throws DataNotFoundException {
        projectAccess.requireProject(projectSlug, Permission.READ);
        return service.read(projectSlug, requestParams);
    }

    @Override
    public SprintDTO read(final String projectSlug, final UUID sprintId)
            throws DataNotFoundException {
        projectAccess.requireProject(projectSlug, Permission.READ);
        return service.read(projectSlug, sprintId);
    }
}
