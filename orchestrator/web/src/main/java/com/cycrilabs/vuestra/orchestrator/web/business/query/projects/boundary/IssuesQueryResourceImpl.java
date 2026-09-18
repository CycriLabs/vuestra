package com.cycrilabs.vuestra.orchestrator.web.business.query.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.IssuesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.IssuesQueryResource;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.client.rest.issues.entity.IssuesRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class IssuesQueryResourceImpl implements IssuesQueryResource {
    private final IssuesQueryService service;

    @Override
    public ListDTO<IssueDTO> read(final IssuesRequestParamDTO requestParams) {
        return service.read(
                ListRequestParamMapper.apply(IssuesRequestDTO.builder(), requestParams)
                        .parents(requestParams.getParents())
                        .projects(requestParams.getProjects())
                        .build()
        );
    }

    @Override
    public IssueDTO read(final UUID id) {
        try {
            return service.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<IssueDTO> readChildren(final UUID id, final ListRequestParamDTO requestParams) {
        try {
            return service.readChildren(id, ListRequestParamMapper.toPageRequest(requestParams));
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
