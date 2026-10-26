package com.cycrilabs.vuestra.orchestrator.api.business.command.documents.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UpdateDocumentDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UploadDocumentProcessRequestDTO;

public interface DocumentsCommandService {
    ProcessResponseDTO<AttachmentDTO> uploadDocument(
            @NotNull final UploadDocumentProcessRequestDTO payload);

    ProcessResponseDTO<AttachmentDTO> update(@NotNull final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateDocumentDTO> request);

    ProcessResponseDTO<Void> delete(@NotNull final UUID id);
}
