package com.cycrilabs.vuestra.orchestrator.api.business.command.documents.boundary;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UploadDocumentProcessRequestDTO;

public interface DocumentsCommandService {
    ProcessResponseDTO<AttachmentDTO> uploadDocument(
            @NotNull final UploadDocumentProcessRequestDTO payload);
}
