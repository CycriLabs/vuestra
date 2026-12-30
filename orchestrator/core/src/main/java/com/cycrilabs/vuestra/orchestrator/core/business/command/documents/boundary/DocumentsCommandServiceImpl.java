package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.CreateDocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.DocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.UpdateDocumentFolderDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseMetadataDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.boundary.DocumentsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UpdateDocumentDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UploadDocumentProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.CreateDocumentFolderProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.DeleteDocumentFolderProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.DeleteDocumentProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.DocumentsAttachmentController;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.RestoreDocumentVersionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.UpdateDocumentFolderProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.UpdateDocumentProcess;

@RequiredArgsConstructor
@RequestScoped
public class DocumentsCommandServiceImpl implements DocumentsCommandService {
    private final ProcessStarter processStarter;
    private final DocumentsAttachmentController documentsController;

    @Override
    public ProcessResponseDTO<AttachmentDTO> uploadDocument(
            final UploadDocumentProcessRequestDTO payload) {
        final AttachmentDTO attachment = documentsController.upload(
                payload.getPayload() == null ? null : payload.getPayload().getData(),
                payload.getAttachment());
        return createResponse(attachment);
    }

    @Override
    public ProcessResponseDTO<AttachmentDTO> update(final UUID id,
            final ProcessRequestDTO<UpdateDocumentDTO> request) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(UpdateDocumentProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(DeleteDocumentProcess.class, variables);
    }

    @Override
    public ProcessResponseDTO<AttachmentDTO> uploadVersion(final UUID id,
            final UploadedFile file) {
        return createResponse(documentsController.uploadVersion(id, file));
    }

    @Override
    public ProcessResponseDTO<AttachmentDTO> restoreVersion(final UUID id, final int version) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id),
                Map.entry(RestoreDocumentVersionProcess.VERSION, Integer.valueOf(version))
        );
        return processStarter.startProcess(RestoreDocumentVersionProcess.class, variables);
    }

    @Override
    public ProcessResponseDTO<DocumentFolderDTO> createFolder(
            final ProcessRequestDTO<CreateDocumentFolderDTO> request) {
        return processStarter.startProcess(CreateDocumentFolderProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<DocumentFolderDTO> updateFolder(final UUID id,
            final ProcessRequestDTO<UpdateDocumentFolderDTO> request) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(UpdateDocumentFolderProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<Void> deleteFolder(final UUID id) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(DeleteDocumentFolderProcess.class, variables);
    }

    private static <T> ProcessResponseDTO<T> createResponse(final T data) {
        final ProcessResponseDTO<T> response = new ProcessResponseDTO<>();
        response.setMetadata(new ProcessResponseMetadataDTO());
        response.setData(data);
        return response;
    }
}
