package com.cycrilabs.vuestra.orchestrator.api.business.command.documents.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.CreateDocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.DocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.UpdateDocumentFolderDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UpdateDocumentDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UploadDocumentProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;

public interface DocumentsCommandService {
    ProcessResponseDTO<AttachmentDTO> uploadDocument(
            @NotNull final UploadDocumentProcessRequestDTO payload);

    ProcessResponseDTO<AttachmentDTO> update(@NotNull final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateDocumentDTO> request);

    ProcessResponseDTO<Void> delete(@NotNull final UUID id);

    ProcessResponseDTO<AttachmentDTO> uploadVersion(@NotNull final UUID id,
            @NotNull final UploadedFile file);

    ProcessResponseDTO<AttachmentDTO> restoreVersion(@NotNull final UUID id, final int version);

    ProcessResponseDTO<DocumentFolderDTO> createFolder(
            @NotNull @Valid final ProcessRequestDTO<CreateDocumentFolderDTO> request);

    ProcessResponseDTO<DocumentFolderDTO> updateFolder(@NotNull final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateDocumentFolderDTO> request);

    ProcessResponseDTO<Void> deleteFolder(@NotNull final UUID id);
}
