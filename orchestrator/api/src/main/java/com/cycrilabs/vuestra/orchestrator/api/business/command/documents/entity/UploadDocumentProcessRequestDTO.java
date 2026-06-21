package com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity;

import java.io.InputStream;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;

@Getter
@Setter
public class UploadDocumentProcessRequestDTO {
    private InputStream attachment;
    private ProcessRequestDTO<CreateAttachmentDTO> payload;
}
