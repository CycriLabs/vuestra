package com.cycrilabs.vuestra.orchestrator.api.business.command.projects.entity;

import java.io.InputStream;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;

@Getter
@Setter
public class UploadProjectAttachmentProcessRequestDTO {
    private InputStream file;
    /**
     * Name of the uploaded file.
     */
    private String fileName;
    /**
     * MIME type of the uploaded file.
     */
    private String mimeType;
    private ProcessRequestDTO<CreateProjectAttachmentDTO> payload;
}
