package com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueRelationshipDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface IssueRelationshipsQueryService {
    /**
     * Get all relationships for an issue
     *
     * @param projectSlug The project slug
     * @param businessId The issue business ID
     * @return List of relationships
     */
    ListDTO<IssueRelationshipDTO> read(final String projectSlug, final String businessId)
            throws DataNotFoundException;
}
