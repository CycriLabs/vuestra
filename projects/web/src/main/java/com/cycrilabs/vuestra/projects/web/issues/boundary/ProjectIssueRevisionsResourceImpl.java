package com.cycrilabs.vuestra.projects.web.issues.boundary;


import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssueRevisionsService;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRevisionDTO;
import com.cycrilabs.vuestra.projects.client.rest.issues.boundary.ProjectIssueRevisionsResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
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
                    ListRequestParamMapper.toPageRequest(queryParams));
        } catch (final DataNotFoundException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
