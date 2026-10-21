package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseMetadataDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.CreateProjectAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.CreateProjectPayloadDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity.UploadProjectAttachmentProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.entity.ProjectAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.CreateProjectProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.DeleteProjectProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control.UpdateProjectProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.projects.entity.ProjectProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAttachmentMetaData;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAttachmentOwner;
import com.cycrilabs.vuestra.orchestrator.core.business.query.projects.control.ProjectAttachmentsController;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ProjectsCommandServiceImpl implements ProjectsCommandService {
    private final ProcessStarter processStarter;
    private final ProjectAttachmentsController attachmentsController;

    @Override
    public ProcessResponseDTO<Void> create(
            final ProcessRequestDTO<CreateProjectPayloadDTO> request) {
        return processStarter.startProcess(CreateProjectProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<String> update(final String slug,
            final ProcessRequestDTO<UpdateProjectDTO> request) {
        final Map<String, Object> variables = Map.of(ProjectProcessConstants.PROJECT_SLUG, slug);
        return processStarter.startProcess(UpdateProjectProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<String> delete(final String slug) {
        final Map<String, Object> variables = Map.of(ProjectProcessConstants.PROJECT_SLUG, slug);
        return processStarter.startProcess(DeleteProjectProcess.class, variables);
    }

    @Override
    public ProcessResponseDTO<ProjectAttachmentDTO> uploadAttachment(final String slug,
            final UploadProjectAttachmentProcessRequestDTO request) throws DataNotFoundException {
        return upload(ProjectAttachmentOwner.project(slug), request);
    }

    @Override
    public void deleteAttachment(final String slug, final UUID attachmentId)
            throws DataNotFoundException {
        attachmentsController.delete(ProjectAttachmentOwner.project(slug), attachmentId);
    }

    @Override
    public ProcessResponseDTO<ProjectAttachmentDTO> uploadIssueAttachment(final String slug,
            final String businessId, final UploadProjectAttachmentProcessRequestDTO request)
            throws DataNotFoundException {
        return upload(ProjectAttachmentOwner.issue(slug, businessId), request);
    }

    @Override
    public void deleteIssueAttachment(final String slug, final String businessId,
            final UUID attachmentId) throws DataNotFoundException {
        attachmentsController.delete(ProjectAttachmentOwner.issue(slug, businessId),
                attachmentId);
    }

    private ProcessResponseDTO<ProjectAttachmentDTO> upload(final ProjectAttachmentOwner owner,
            final UploadProjectAttachmentProcessRequestDTO request) throws DataNotFoundException {
        final CreateProjectAttachmentDTO payload =
                request.getPayload() == null ? null : request.getPayload().getData();
        final ProjectAttachmentMetaData metaData = new ProjectAttachmentMetaData(
                request.getFileName(), request.getMimeType(),
                payload == null ? null : payload.getDisplayName());
        final ProjectAttachmentDTO attachment =
                attachmentsController.upload(owner, request.getFile(), metaData);

        final ProcessResponseDTO<ProjectAttachmentDTO> response = new ProcessResponseDTO<>();
        response.setMetadata(new ProcessResponseMetadataDTO());
        response.setData(attachment);
        return response;
    }
}
