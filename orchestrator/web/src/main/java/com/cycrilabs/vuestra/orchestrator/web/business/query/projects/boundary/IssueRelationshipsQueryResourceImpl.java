package com.cycrilabs.vuestra.orchestrator.web.business.query.projects.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.IssueRelationshipsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.IssueRelationshipsQueryResource;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class IssueRelationshipsQueryResourceImpl implements IssueRelationshipsQueryResource {
    private final IssueRelationshipsQueryService service;

    @Override
    public ListDTO<IssueRelationshipDTO> read(final String projectSlug, final String businessId) {
        try {
            return service.read(projectSlug, businessId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
