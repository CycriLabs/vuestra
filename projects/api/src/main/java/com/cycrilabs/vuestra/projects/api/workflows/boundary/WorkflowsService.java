package com.cycrilabs.vuestra.projects.api.workflows.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowTransitionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

public interface WorkflowsService {
    WorkflowDTO create(@NotNull CreateWorkflowDTO workflow) throws DuplicateEntityKeyException;

    ListDTO<WorkflowDTO> read(PageRequestDTO requestParams);

    WorkflowDTO read(@NotNull UUID id) throws DataNotFoundException;

    void update(@NotNull UUID id, @NotNull UpdateWorkflowDTO workflow) throws DataNotFoundException;

    void delete(@NotNull UUID id) throws DataNotFoundException;

    ListDTO<WorkflowTransitionDTO> getValidTransitions(@NotNull UUID id, @NotNull UUID stateId)
            throws DataNotFoundException;
}
