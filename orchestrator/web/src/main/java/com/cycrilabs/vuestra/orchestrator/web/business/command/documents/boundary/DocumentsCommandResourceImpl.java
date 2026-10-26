package com.cycrilabs.vuestra.orchestrator.web.business.command.documents.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.jax.rs.ext.mappers.PayloadTooLargeException;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.boundary.DocumentsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.DocumentConstants;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UpdateDocumentDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.documents.boundary.DocumentsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.documents.entity.UploadDocumentProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.web.infrastructure.UploadedFiles;

@RequiredArgsConstructor
@RequestScoped
public class DocumentsCommandResourceImpl implements DocumentsCommandResource {
    private final DocumentsCommandService service;

    @Override
    public ProcessResponseDTO<AttachmentDTO> uploadDocument(
            final UploadDocumentProcessRequestDTO payload) {
        if (payload.getAttachment() != null
                && payload.getAttachment().size() > DocumentConstants.MAX_SIZE) {
            throw new PayloadTooLargeException("The document exceeds the maximum size of 100 MB");
        }
        final var request =
                new com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UploadDocumentProcessRequestDTO();
        request.setAttachment(UploadedFiles.of(payload.getAttachment()));
        request.setPayload(payload.getPayload());
        return service.uploadDocument(request);
    }

    @Override
    public ProcessResponseDTO<AttachmentDTO> update(final UUID id,
            final ProcessRequestDTO<UpdateDocumentDTO> request) {
        return service.update(id, request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id) {
        return service.delete(id);
    }
}
