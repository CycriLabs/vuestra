package com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary;

import java.io.OutputStream;
import java.util.UUID;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.persons.entity.PersonSummaryDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.entity.ProjectAttachmentDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ProjectsQueryService {
    ListDTO<ProjectDTO> read(@Valid final ProjectsRequestDTO requestParams);

    ProjectDTO read(final String slug) throws DataNotFoundException;

    /**
     * The persons assigned to issues of a project, ordered by last and first name unless the
     * request sorts otherwise.
     *
     * @throws jakarta.ws.rs.BadRequestException
     *         if the request sorts by another field than {@code firstName} or {@code lastName}
     */
    ListDTO<PersonSummaryDTO> getProjectAssignees(final String slug,
            @Valid final PageRequestDTO requestParams) throws DataNotFoundException;

    /**
     * List the attachments of a project, newest first.
     */
    ListDTO<ProjectAttachmentDTO> readAttachments(final String slug) throws DataNotFoundException;

    ProjectAttachmentDTO readAttachment(final String slug, final UUID attachmentId)
            throws DataNotFoundException;

    void writeAttachment(final String slug, final UUID attachmentId,
            final OutputStream outputStream) throws DataNotFoundException;

    /**
     * List the attachments of an issue, newest first.
     */
    ListDTO<ProjectAttachmentDTO> readIssueAttachments(final String slug,
            final String businessId) throws DataNotFoundException;

    ProjectAttachmentDTO readIssueAttachment(final String slug, final String businessId,
            final UUID attachmentId) throws DataNotFoundException;

    void writeIssueAttachment(final String slug, final String businessId,
            final UUID attachmentId, final OutputStream outputStream)
            throws DataNotFoundException;

    /**
     * Owner, visibility and entries of a project, with names; requires {@code MANAGE}.
     */
    AccessDTO readAccess(final String slug) throws DataNotFoundException;
}
