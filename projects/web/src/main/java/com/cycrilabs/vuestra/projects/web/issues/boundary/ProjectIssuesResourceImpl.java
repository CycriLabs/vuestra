package com.cycrilabs.vuestra.projects.web.issues.boundary;

import java.util.stream.Collectors;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.UpdateIssueDTO;
import com.cycrilabs.vuestra.projects.client.rest.issues.boundary.ProjectIssuesResource;
import com.cycrilabs.vuestra.projects.client.rest.issues.entity.IssuesRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectIssuesResourceImpl implements ProjectIssuesResource {
    private final ProjectIssuesService controller;

    @RolesAllowed("issues-create")
    @Override
    public IssueDTO create(@NotNull final String projectSlug, @NotNull final CreateIssueDTO issue) {
        try {
            return controller.create(projectSlug, issue);
        } catch (final DataNotFoundException e) {
            throw new InternalServerErrorException(e.getMessage());
        }
    }

    @Override
    public ListDTO<IssueDTO> read(@NotNull final String projectSlug,
            @NotNull final IssuesRequestParamDTO queryParams) {
        return controller.read(projectSlug, IssuesRequestDTO.builder()
                .parents(queryParams.getParents())
                .projects(queryParams.getProjects())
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
    public IssueDTO read(@NotNull final String projectSlug, @NotNull final String businessId) {
        try {
            return controller.read(projectSlug, businessId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public ListDTO<IssueDTO> readChildren(@NotNull final String projectSlug,
            @NotNull final String businessId, @NotNull final ListRequestParamDTO queryParams) {
        try {
            return controller.readChildren(projectSlug, businessId, PageRequestDTO.builder()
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
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public IssueDTO readParent(@NotNull final String projectSlug,
            @NotNull final String businessId) {
        try {
            return controller.readParent(projectSlug, businessId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public Response update(@NotNull final String projectSlug, @NotNull final String businessId,
            @NotNull final UpdateIssueDTO issue) {
        try {
            controller.update(projectSlug, businessId, issue);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public Response delete(@NotNull final String projectSlug, @NotNull final String businessId) {
        try {
            controller.delete(projectSlug, businessId);
            return Response.noContent()
                    .build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }
}
