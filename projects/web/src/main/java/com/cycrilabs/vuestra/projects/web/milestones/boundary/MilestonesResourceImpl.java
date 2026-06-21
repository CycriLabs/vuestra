package com.cycrilabs.vuestra.projects.web.milestones.boundary;

import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.projects.api.milestones.boundary.MilestonesService;
import com.cycrilabs.vuestra.projects.api.milestones.entity.CreateMilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestonesRequestDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.UpdateMilestoneDTO;
import com.cycrilabs.vuestra.projects.client.rest.milestones.boundary.ProjectMilestonesResource;
import com.cycrilabs.vuestra.projects.client.rest.milestones.entity.MilestonesRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@RequestScoped
public class MilestonesResourceImpl implements ProjectMilestonesResource {
    private final MilestonesService controller;

    @Override
    public MilestoneDTO create(final String projectSlug, final CreateMilestoneDTO payload,
            final ExecutionParamDTO executionParams) {
        try {
            return controller.create(projectSlug, payload);
        } catch (final DuplicateEntityKeyException e) {
            throw new BadRequestException(e.getMessage());
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<MilestoneDTO> read(final String projectSlug,
            final MilestonesRequestParamDTO queryParams) {
        return controller.read(projectSlug, MilestonesRequestDTO.builder()
                .top(queryParams.getTop())
                .skip(queryParams.getSkip())
                .sort(queryParams.getSort()
                        .stream()
                        .map(sort -> SortRequestDTO.builder()
                                .field(sort.getField())
                                .order(sort.getOrder())
                                .build())
                        .collect(Collectors.toSet()))
                .build());
    }

    @Override
    public MilestoneDTO read(final UUID milestoneId) {
        try {
            return controller.read(milestoneId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response update(final UUID milestoneId,
            final UpdateMilestoneDTO payload, final ExecutionParamDTO executionParams) {
        try {
            controller.update(milestoneId, payload);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response delete(final UUID milestoneId) {
        try {
            controller.delete(milestoneId);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}

