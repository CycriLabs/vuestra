package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.IssuesQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.issues.boundary.IssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class IssuesQueryServiceImpl implements IssuesQueryService {
    private final ProjectAccess projectAccess;
    private final IssuesService service;

    @Override
    public ListDTO<IssueDTO> read(final IssuesRequestDTO requestParams) {
        return service.read(requestParams, projectAccess.context());
    }

    @Override
    public IssueDTO read(final UUID id) throws DataNotFoundException {
        projectAccess.requireIssue(id, Permission.READ);
        return service.read(id);
    }

    @Override
    public ListDTO<IssueDTO> readChildren(final UUID id, final PageRequestDTO requestParams)
            throws DataNotFoundException {
        projectAccess.requireIssue(id, Permission.READ);
        return service.readChildren(id, requestParams);
    }
}
