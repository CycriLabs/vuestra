package com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ProjectSprintsQueryService {
    ListDTO<SprintDTO> read(@NotNull final String projectSlug,
            @NotNull final SprintsRequestDTO requestParams) throws DataNotFoundException;

    SprintDTO read(@NotNull final String projectSlug, @NotNull final UUID sprintId)
            throws DataNotFoundException;
}
