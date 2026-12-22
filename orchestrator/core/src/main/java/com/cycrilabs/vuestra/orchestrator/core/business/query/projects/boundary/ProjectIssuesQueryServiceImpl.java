package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectIssuesQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectIssuesQueryServiceImpl implements ProjectIssuesQueryService {
    private final ProjectAccess projectAccess;
    private final ProjectIssuesService service;

    @Override
    public ListDTO<IssueDTO> read(final String slug, final IssuesRequestDTO requestParams) {
        projectAccess.requireProject(slug, Permission.READ);
        return service.read(slug, requestParams);
    }

    @Override
    public IssueDTO read(final String slug, final String issueSlug) throws DataNotFoundException {
        projectAccess.requireProject(slug, Permission.READ);
        return service.read(slug, issueSlug);
    }
}
