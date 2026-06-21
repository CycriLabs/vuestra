package com.cycrilabs.vuestra.projects.api.issues.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface IssuesService {
    ListDTO<IssueDTO> read(IssuesRequestDTO requestParams);

    IssueDTO read(UUID id) throws DataNotFoundException;

    void bulkDelete(BulkDeleteIssuesDTO bulkDeleteRequest);

    ListDTO<IssueDTO> readChildren(UUID id, PageRequestDTO pageRequest)
            throws DataNotFoundException;
}
