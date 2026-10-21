package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseMetadataDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.boundary.DocumentsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UploadDocumentProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control.DocumentsAttachmentController;

@RequiredArgsConstructor
@RequestScoped
public class DocumentsCommandServiceImpl implements DocumentsCommandService {
    private final DocumentsAttachmentController documentsController;

    @Override
    public ProcessResponseDTO<AttachmentDTO> uploadDocument(
            final UploadDocumentProcessRequestDTO payload) {
        final AttachmentDTO attachment = documentsController.upload(
                payload.getPayload() == null ? null : payload.getPayload().getData(),
                payload.getAttachment());
        final ProcessResponseDTO<AttachmentDTO> response = new ProcessResponseDTO<>();
        response.setMetadata(new ProcessResponseMetadataDTO());
        response.setData(attachment);
        return response;
    }
}
