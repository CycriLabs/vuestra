package com.cycrilabs.vuestra.orchestrator.web.business.command.documents.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import org.jboss.resteasy.reactive.multipart.FileUpload;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.CreateDocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.DocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.UpdateDocumentFolderDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.jax.rs.ext.mappers.PayloadTooLargeException;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.boundary.DocumentsCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.DocumentConstants;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UpdateDocumentDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.documents.boundary.DocumentsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.documents.entity.UploadDocumentProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.documents.entity.UploadDocumentVersionRequestDTO;
import com.cycrilabs.vuestra.orchestrator.web.infrastructure.UploadedFiles;

@RequiredArgsConstructor
@RequestScoped
public class DocumentsCommandResourceImpl implements DocumentsCommandResource {
    private final DocumentsCommandService service;

    @Override
    public ProcessResponseDTO<AttachmentDTO> uploadDocument(
            final UploadDocumentProcessRequestDTO payload) {
        checkSize(payload.getAttachment());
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

    @Override
    public ProcessResponseDTO<AttachmentDTO> uploadVersion(final UUID id,
            final UploadDocumentVersionRequestDTO payload) {
        checkSize(payload.getAttachment());
        return service.uploadVersion(id, UploadedFiles.of(payload.getAttachment()));
    }

    @Override
    public ProcessResponseDTO<AttachmentDTO> restoreVersion(final UUID id, final int version) {
        return service.restoreVersion(id, version);
    }

    @Override
    public ProcessResponseDTO<DocumentFolderDTO> createFolder(
            final ProcessRequestDTO<CreateDocumentFolderDTO> request) {
        return service.createFolder(request);
    }

    @Override
    public ProcessResponseDTO<DocumentFolderDTO> updateFolder(final UUID id,
            final ProcessRequestDTO<UpdateDocumentFolderDTO> request) {
        return service.updateFolder(id, request);
    }

    @Override
    public ProcessResponseDTO<Void> deleteFolder(final UUID id) {
        return service.deleteFolder(id);
    }

    private static void checkSize(final FileUpload upload) {
        if (upload != null && upload.size() > DocumentConstants.MAX_SIZE) {
            throw new PayloadTooLargeException("The document exceeds the maximum size of 100 MB");
        }
    }
}
