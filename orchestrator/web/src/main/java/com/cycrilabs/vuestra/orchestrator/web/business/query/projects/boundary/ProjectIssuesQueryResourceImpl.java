package com.cycrilabs.vuestra.orchestrator.web.business.query.projects.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectIssuesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.ProjectIssuesQueryResource;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.client.rest.issues.entity.IssuesRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectIssuesQueryResourceImpl implements ProjectIssuesQueryResource {
    private final ProjectIssuesQueryService service;

    @Override
    public ListDTO<IssueDTO> read(final String slug, final IssuesRequestParamDTO requestParams) {
        return service.read(slug,
                ListRequestParamMapper.apply(IssuesRequestDTO.builder(), requestParams)
                        .parents(requestParams.getParents())
                        .projects(requestParams.getProjects())
                        .build());
    }

    @Override
    public IssueDTO read(final String slug, final String issueSlug) {
        try {
            return service.read(slug, issueSlug);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
