package com.cycrilabs.vuestra.projects.web.issues.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.api.issues.boundary.IssueRelationshipsService;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueRelationshipDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipDTO;
import com.cycrilabs.vuestra.projects.client.rest.issues.boundary.IssueRelationshipsResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class IssueRelationshipsResourceImpl implements IssueRelationshipsResource {
    private final IssueRelationshipsService service;

    @Transactional
    @Override
    public IssueRelationshipDTO create(@NotNull final String projectSlug,
            @NotNull final String businessId,
            @NotNull final CreateIssueRelationshipDTO relationshipDTO
    ) {
        try {
            return service.create(projectSlug, businessId, relationshipDTO);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Transactional
    @Override
    public ListDTO<IssueRelationshipDTO> read(@NotNull final String projectSlug,
            @NotNull final String businessId) {
        try {
            return service.read(projectSlug, businessId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @Transactional
    @Override
    public Response delete(@NotNull final String projectSlug, @NotNull final String businessId,
            @NotNull final UUID relationshipId) {
        try {
            service.delete(projectSlug, businessId, relationshipId);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }
}
