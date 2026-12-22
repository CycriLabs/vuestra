package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectIssueRevisionsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssueRevisionsService;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRevisionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectIssueRevisionsQueryServiceImpl implements ProjectIssueRevisionsQueryService {
    private final ProjectAccess projectAccess;
    private final ProjectIssueRevisionsService service;

    @Override
    public ListDTO<IssueRevisionDTO> read(final String projectSlug, final String businessId,
            final PageRequestDTO listRequestParamDTO) throws DataNotFoundException {
        projectAccess.requireProject(projectSlug, Permission.READ);
        return service.read(projectSlug, businessId, listRequestParamDTO);
    }
}
