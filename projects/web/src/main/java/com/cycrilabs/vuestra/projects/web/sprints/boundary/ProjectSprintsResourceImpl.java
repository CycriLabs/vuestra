package com.cycrilabs.vuestra.projects.web.sprints.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.api.sprints.boundary.ProjectSprintsService;
import com.cycrilabs.vuestra.projects.api.sprints.entity.CompleteSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.CreateSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.InvalidSprintException;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintCompletionDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.StartSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.UpdateSprintDTO;
import com.cycrilabs.vuestra.projects.client.rest.sprints.boundary.ProjectSprintsResource;
import com.cycrilabs.vuestra.projects.client.rest.sprints.entity.SprintsRequestParamDTO;
import com.cycrilabs.vuestra.projects.client.rest.sprints.entity.SprintsRequestParamMapper;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectSprintsResourceImpl implements ProjectSprintsResource {
    private final ProjectSprintsService controller;

    @Override
    public SprintDTO create(final String projectSlug, final CreateSprintDTO payload) {
        try {
            return controller.create(projectSlug, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidSprintException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ListDTO<SprintDTO> read(final String projectSlug,
            final SprintsRequestParamDTO requestParams) {
        try {
            return controller.read(projectSlug,
                    SprintsRequestParamMapper.toSprintsRequest(requestParams));
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public SprintDTO read(final String projectSlug, final UUID sprintId) {
        try {
            return controller.read(projectSlug, sprintId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response update(final String projectSlug, final UUID sprintId,
            final UpdateSprintDTO payload) {
        try {
            controller.update(projectSlug, sprintId, payload);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidSprintException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public Response delete(final String projectSlug, final UUID sprintId) {
        try {
            controller.delete(projectSlug, sprintId);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidSprintException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public SprintDTO start(final String projectSlug, final UUID sprintId,
            final StartSprintDTO payload) {
        try {
            return controller.start(projectSlug, sprintId, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidSprintException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public SprintCompletionDTO complete(final String projectSlug, final UUID sprintId,
            final CompleteSprintDTO payload) {
        try {
            return controller.complete(projectSlug, sprintId, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidSprintException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
