package com.cycrilabs.vuestra.projects.web.issues.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.projects.api.issues.boundary.IssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkIssuesResultDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkUpdateIssuesDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.client.rest.issues.boundary.IssuesResource;
import com.cycrilabs.vuestra.projects.client.rest.issues.entity.IssuesRequestParamDTO;
import com.cycrilabs.vuestra.projects.client.rest.issues.entity.IssuesRequestParamMapper;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class IssuesResourceImpl implements IssuesResource {
    /**
     * The standalone resources know nothing about the user's person and organizations, so they
     * only see issues of projects visible to all authenticated users; the platform uses the
     * orchestrator.
     */
    private static final AccessContext ACCESS_CONTEXT = AccessContext.of(null, List.of());
    private final IssuesService controller;

    @Override
    public ListDTO<IssueDTO> read(@NotNull final IssuesRequestParamDTO queryParams) {
        return controller.read(IssuesRequestParamMapper.toIssuesRequest(queryParams),
                ACCESS_CONTEXT);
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
    public BulkIssuesResultDTO bulkUpdate(final BulkUpdateIssuesDTO bulkUpdateRequest) {
        return controller.bulkUpdate(bulkUpdateRequest);
    }

    @Override
    public BulkIssuesResultDTO bulkDelete(final BulkDeleteIssuesDTO bulkDeleteRequest) {
        return controller.bulkDelete(bulkDeleteRequest);
    }

    @Override
    public ListDTO<IssueDTO> readChildren(final UUID id,
            @NotNull final ListRequestParamDTO queryParams) {
        try {
            return controller.readChildren(id,
                    ListRequestParamMapper.toPageRequest(queryParams));
        } catch (final DataNotFoundException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
