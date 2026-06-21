package com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface IssuesQueryService {
    ListDTO<IssueDTO> read(@Valid final IssuesRequestDTO requestParams);

    IssueDTO read(final UUID id) throws DataNotFoundException;

    /**
     * Get all child issues for a given parent issue.
     *
     * @param id The parent issue ID.
     * @param requestParams The pagination and sorting parameters.
     * @return Paginated list of child issues.
     */
    ListDTO<IssueDTO> readChildren(final UUID id, @Valid final PageRequestDTO requestParams)
            throws DataNotFoundException;
}
