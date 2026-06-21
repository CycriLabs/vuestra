package com.cycrilabs.vuestra.orchestrator.web.business.query.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.WorkflowsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.WorkflowsQueryResource;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowTransitionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class WorkflowsQueryResourceImpl implements WorkflowsQueryResource {
    private final WorkflowsQueryService service;

    @Override
    public ListDTO<WorkflowDTO> read(final ListRequestParamDTO requestParams) {
        return service.read(PageRequestDTO.builder()
                // TODO
                .build());
    }

    @Override
    public WorkflowDTO read(final UUID id) {
        try {
            return service.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<WorkflowTransitionDTO> getValidTransitions(final UUID id, final UUID stateId) {
        try {
            return service.getValidTransitions(id, stateId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
