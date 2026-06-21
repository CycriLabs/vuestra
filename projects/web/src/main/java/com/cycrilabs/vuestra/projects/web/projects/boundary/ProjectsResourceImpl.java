package com.cycrilabs.vuestra.projects.web.projects.boundary;

import java.util.stream.Collectors;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.projects.api.projects.boundary.ProjectsService;
import com.cycrilabs.vuestra.projects.api.projects.entity.CreateProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectsRequestDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;
import com.cycrilabs.vuestra.projects.client.rest.projects.boundary.ProjectsResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectsResourceImpl implements ProjectsResource {
    private final ProjectsService controller;

    @RolesAllowed("projects-create")
    @Override
    public ProjectDTO create(@NotNull final CreateProjectDTO project,
            final ExecutionParamDTO executionParams) {
        try {
            return controller.create(project);
        } catch (final DuplicateEntityKeyException e) {
            throw new BadRequestException(e);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<ProjectDTO> read(@NotNull final ProjectsRequestDTO requestParams) {
        return controller.read(requestParams);
    }

    @Override
    public ProjectDTO read(@NotNull final String slug) {
        try {
            return controller.read(slug);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response update(@NotNull final String slug, @NotNull final UpdateProjectDTO project) {
        try {
            controller.update(slug, project);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response delete(@NotNull final String slug) {
        try {
            controller.delete(slug);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public ListDTO<String> getProjectAssignees(final String slug,
            final ListRequestParamDTO queryParams) {
        try {
            return controller.getProjectAssignees(slug, PageRequestDTO.builder()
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
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
