package com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRevisionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ProjectIssueRevisionsQueryService {
    ListDTO<IssueRevisionDTO> read(final String projectSlug, final String businessId,
            @Valid final PageRequestDTO listRequestParamDTO) throws DataNotFoundException;
}
