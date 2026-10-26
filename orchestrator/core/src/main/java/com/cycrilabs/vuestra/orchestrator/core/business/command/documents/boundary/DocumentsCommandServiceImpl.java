package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseMetadataDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.boundary.DocumentsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UpdateDocumentDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UploadDocumentProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.DeleteDocumentProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.DocumentsAttachmentController;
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

    private static <T> ProcessResponseDTO<T> createResponse(final T data) {
        final ProcessResponseDTO<T> response = new ProcessResponseDTO<>();
        response.setMetadata(new ProcessResponseMetadataDTO());
        response.setData(data);
        return response;
    }
}
