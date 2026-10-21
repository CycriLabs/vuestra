package com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.CreateProjectPayloadDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.UploadProjectAttachmentProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.entity.ProjectAttachmentDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ProjectsCommandService {
    ProcessResponseDTO<Void> create(
            @NotNull @Valid final ProcessRequestDTO<CreateProjectPayloadDTO> request);

    ProcessResponseDTO<String> update(final String slug,
            @NotNull @Valid final ProcessRequestDTO<UpdateProjectDTO> request);

    ProcessResponseDTO<String> delete(final String slug);

    ProcessResponseDTO<ProjectAttachmentDTO> uploadAttachment(final String slug,
            @NotNull final UploadProjectAttachmentProcessRequestDTO request)
            throws DataNotFoundException;

    void deleteAttachment(final String slug, final UUID attachmentId)
            throws DataNotFoundException;

    ProcessResponseDTO<ProjectAttachmentDTO> uploadIssueAttachment(final String slug,
            final String businessId, @NotNull final UploadProjectAttachmentProcessRequestDTO request)
            throws DataNotFoundException;

    void deleteIssueAttachment(final String slug, final String businessId,
            final UUID attachmentId) throws DataNotFoundException;
}
