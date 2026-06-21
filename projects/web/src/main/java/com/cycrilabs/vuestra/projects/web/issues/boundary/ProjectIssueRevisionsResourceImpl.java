package com.cycrilabs.vuestra.projects.web.issues.boundary;

import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssueRevisionsService;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRevisionDTO;
import com.cycrilabs.vuestra.projects.client.rest.issues.boundary.ProjectIssueRevisionsResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectIssueRevisionsResourceImpl implements ProjectIssueRevisionsResource {
    private final ProjectIssueRevisionsService service;

    @Override
    public ListDTO<IssueRevisionDTO> read(@NotNull final String projectSlug,
            @NotNull final String businessId,
            @NotNull final ListRequestParamDTO queryParams) {
        try {
            return service.read(projectSlug, businessId,
                    PageRequestDTO.builder()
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
