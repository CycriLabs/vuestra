package com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowTransitionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface WorkflowsQueryService {
    ListDTO<WorkflowDTO> read(@Valid final PageRequestDTO requestParams);

    WorkflowDTO read(final UUID id) throws DataNotFoundException;

    ListDTO<WorkflowTransitionDTO> getValidTransitions(final UUID id, final UUID stateId)
            throws DataNotFoundException;
}
