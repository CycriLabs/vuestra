package com.cycrilabs.vuestra.orchestrator.core.business.query.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.WorkflowsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAccess;
import com.cycrilabs.vuestra.projects.api.workflows.boundary.WorkflowsService;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowTransitionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class WorkflowsQueryServiceImpl implements WorkflowsQueryService {
    private final ProjectAccess projectAccess;
    private final WorkflowsService service;

    @Override
    public ListDTO<WorkflowDTO> read(final PageRequestDTO requestParams) {
        return service.read(requestParams, projectAccess.context(),
                projectAccess.managesWorkflows());
    }

    @Override
    public WorkflowDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id, projectAccess.context(), projectAccess.managesWorkflows());
    }

    @Override
    public ListDTO<WorkflowTransitionDTO> getValidTransitions(final UUID id, final UUID stateId)
            throws DataNotFoundException {
        return service.getValidTransitions(id, stateId, projectAccess.context(),
                projectAccess.managesWorkflows());
    }
}
