package com.cycrilabs.vuestra.projects.api.issues.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueRelationshipDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface IssueRelationshipsService {
    IssueRelationshipDTO create(@NotNull String projectSlug, @NotNull String businessId,
            @NotNull CreateIssueRelationshipDTO relationshipDTO) throws
            DataNotFoundException;

    ListDTO<IssueRelationshipDTO> read(@NotNull String projectSlug, @NotNull String businessId)
            throws DataNotFoundException;

    void delete(@NotNull String projectSlug, @NotNull String businessId,
            @NotNull UUID relationshipId) throws DataNotFoundException;
}
