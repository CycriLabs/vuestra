package com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ProjectIssuesQueryService {
    ListDTO<IssueDTO> read(final String slug, @Valid final IssuesRequestDTO requestParams);

    IssueDTO read(final String slug, final String issueSlug) throws DataNotFoundException;
}
