package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.IssueRelationshipsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.issues.boundary.IssueRelationshipsService;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class IssueRelationshipsQueryServiceImpl implements IssueRelationshipsQueryService {
    private final ProjectAccess projectAccess;
    private final IssueRelationshipsService service;

    @Override
    public ListDTO<IssueRelationshipDTO> read(final String projectSlug, final String businessId)
            throws DataNotFoundException {
        projectAccess.requireProject(projectSlug, Permission.READ);
        return service.read(projectSlug, businessId);
    }
}
