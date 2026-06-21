package com.cycrilabs.vuestra.projects.api.issues.boundary;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRevisionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ProjectIssueRevisionsService {
    ListDTO<IssueRevisionDTO> read(@NotNull String projectSlug, @NotNull String businessId,
            @NotNull PageRequestDTO pageRequest) throws DataNotFoundException;
}
