package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.documents.entity;

import jakarta.ws.rs.core.MediaType;

import lombok.Getter;
import lombok.Setter;

import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;

@Getter
@Setter
public class UploadDocumentProcessRequestDTO {
    /**
     * The document; its name and content type become the original name and MIME type of the
     * attachment.
     */
    @RestForm("document")
    private FileUpload attachment;
    @RestForm
    @PartType(MediaType.APPLICATION_JSON)
    private ProcessRequestDTO<CreateAttachmentDTO> payload;
}
