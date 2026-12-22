package com.cycrilabs.vuestra.projects.api.issues.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkIssuesResultDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkUpdateIssuesDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface IssuesService {
    /**
     * Read the issues of the projects the context may read.
     */
    ListDTO<IssueDTO> read(IssuesRequestDTO requestParams, AccessContext context);

    IssueDTO read(UUID id) throws DataNotFoundException;

    /**
     * Changes the workflow state and/or assignee of the issues. Issues the change is invalid for
     * are left unchanged and reported as failed, the others are changed.
     */
    BulkIssuesResultDTO bulkUpdate(BulkUpdateIssuesDTO bulkUpdateRequest);

    /**
     * Soft deletes the issues. Issues that do not exist (anymore) are reported as failed.
     */
    BulkIssuesResultDTO bulkDelete(BulkDeleteIssuesDTO bulkDeleteRequest);

    ListDTO<IssueDTO> readChildren(UUID id, PageRequestDTO pageRequest)
            throws DataNotFoundException;
}
