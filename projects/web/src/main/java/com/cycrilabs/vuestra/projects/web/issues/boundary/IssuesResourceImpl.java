package com.cycrilabs.vuestra.projects.web.issues.boundary;

import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.projects.api.issues.boundary.IssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.client.rest.issues.boundary.IssuesResource;
import com.cycrilabs.vuestra.projects.client.rest.issues.entity.IssuesRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class IssuesResourceImpl implements IssuesResource {
    private final IssuesService controller;

    @Override
    public ListDTO<IssueDTO> read(@NotNull final IssuesRequestParamDTO queryParams) {
        return controller.read(IssuesRequestDTO.builder()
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
    public IssueDTO read(final UUID id) {
        try {
            return controller.read(id);
        } catch (final DataNotFoundException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public Response bulkDelete(final BulkDeleteIssuesDTO bulkDeleteRequest) {
        controller.bulkDelete(bulkDeleteRequest);
        return Response.noContent().build();
    }

    @Override
    public ListDTO<IssueDTO> readChildren(final UUID id,
            @NotNull final ListRequestParamDTO queryParams) {
        try {
            return controller.readChildren(id, PageRequestDTO.builder()
                    .top(queryParams.getTop())
                    .skip(queryParams.getSkip())
                    .sort(queryParams.getSort()
                            .stream()
                            .map(sort -> SortRequestDTO.builder()
                                    .field(sort.getField())
                                    .order(sort.getOrder())
                                    .build())
                            .collect(Collectors.toSet()))
                    .build()
            );
        } catch (final DataNotFoundException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
