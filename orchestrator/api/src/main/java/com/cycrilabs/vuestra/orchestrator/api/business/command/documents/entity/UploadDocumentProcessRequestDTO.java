package com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;

@Getter
@Setter
public class UploadDocumentProcessRequestDTO {
    private UploadedFile attachment;
    private ProcessRequestDTO<CreateAttachmentDTO> payload;
}
