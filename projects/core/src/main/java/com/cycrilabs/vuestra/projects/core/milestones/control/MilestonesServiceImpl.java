package com.cycrilabs.vuestra.projects.core.milestones.control;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.api.milestones.boundary.MilestonesService;
import com.cycrilabs.vuestra.projects.api.milestones.entity.CreateMilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestonesRequestDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.UpdateMilestoneDTO;
import com.cycrilabs.vuestra.projects.core.milestones.boundary.MilestoneRepository;
import com.cycrilabs.vuestra.projects.core.milestones.entity.Milestone;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class MilestonesServiceImpl implements MilestonesService {
    private final MilestoneRepository repository;
    private final MilestoneMapper mapper;

    @Override
    public MilestoneDTO create(final String projectSlug, final CreateMilestoneDTO payload)
            throws DataNotFoundException, DuplicateEntityKeyException {
        final Milestone entity = mapper.fromDTO(payload);
        repository.persistMilestone(projectSlug, entity);
        return mapper.toDTO(entity);
    }

    @Override
    public ListDTO<MilestoneDTO> read(final String projectSlug,
            final MilestonesRequestDTO requestParams) {
        final List<MilestoneDTO> entities = repository.findByFilter(projectSlug, requestParams)
                .stream()
                .map(mapper::toDTO)
                .toList();
        final Long entitiesCount = repository.countByFilter(projectSlug, requestParams);
        return new ListDTO<>(entities, entitiesCount);
    }

    @Override
    public MilestoneDTO read(final UUID milestoneId) throws DataNotFoundException {
        final Milestone entity = repository.findById(milestoneId);
        return mapper.toDTO(entity);
    }

    @Override
    public void update(final UUID milestoneId, final UpdateMilestoneDTO payload)
            throws DataNotFoundException {
        final Milestone entity = repository.findById(milestoneId);
        mapper.patchDTO(payload, entity);
    }

    @Override
    public void delete(final UUID milestoneId) throws DataNotFoundException {
        final Milestone entity = repository.findById(milestoneId);
        entity.setDeleted(true);
    }
}
