package com.cycrilabs.vuestra.orchestrator.web.business.query.projects.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectMilestonesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.projects.boundary.ProjectMilestonesQueryResource;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestonesRequestDTO;
import com.cycrilabs.vuestra.projects.client.rest.milestones.entity.MilestonesRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectMilestonesQueryResourceImpl implements ProjectMilestonesQueryResource {
    private final ProjectMilestonesQueryService service;

    @Override
    public ListDTO<MilestoneDTO> read(final String projectSlug,
            final MilestonesRequestParamDTO requestParams) {
        return service.read(projectSlug,
                ListRequestParamMapper.apply(MilestonesRequestDTO.builder(), requestParams)
                        .build());
    }

    @Override
    public MilestoneDTO read(final UUID milestoneId) {
        try {
            return service.read(milestoneId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}

