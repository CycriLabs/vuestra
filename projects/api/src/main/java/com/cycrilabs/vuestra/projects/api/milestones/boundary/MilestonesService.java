package com.cycrilabs.vuestra.projects.api.milestones.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.projects.api.milestones.entity.CreateMilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestonesRequestDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.UpdateMilestoneDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

public interface MilestonesService {
    MilestoneDTO create(String projectSlug, CreateMilestoneDTO payload) throws
            DuplicateEntityKeyException, DataNotFoundException;

    ListDTO<MilestoneDTO> read(String projectSlug, MilestonesRequestDTO requestParams);

    MilestoneDTO read(UUID milestoneId) throws DataNotFoundException;

    void update(UUID milestoneId, UpdateMilestoneDTO payload) throws DataNotFoundException;

    void delete(UUID milestoneId) throws DataNotFoundException;
}

