package com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestonesRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ProjectMilestonesQueryService {
    ListDTO<MilestoneDTO> read(String projectSlug, @Valid final MilestonesRequestDTO requestParams);

    MilestoneDTO read(final UUID milestoneId) throws DataNotFoundException;
}

