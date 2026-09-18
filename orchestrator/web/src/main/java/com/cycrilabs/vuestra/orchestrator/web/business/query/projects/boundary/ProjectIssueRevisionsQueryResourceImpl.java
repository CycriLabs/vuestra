package com.cycrilabs.vuestra.orchestrator.web.business.query.projects.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectIssueRevisionsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.ProjectIssueRevisionsQueryResource;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRevisionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectIssueRevisionsQueryResourceImpl implements ProjectIssueRevisionsQueryResource {
    private final ProjectIssueRevisionsQueryService service;

    @Override
    public ListDTO<IssueRevisionDTO> read(final String projectSlug, final String businessId,
            final ListRequestParamDTO listRequestParamDTO) {
        try {
            return service.read(projectSlug, businessId,
                    ListRequestParamMapper.toPageRequest(listRequestParamDTO));
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
