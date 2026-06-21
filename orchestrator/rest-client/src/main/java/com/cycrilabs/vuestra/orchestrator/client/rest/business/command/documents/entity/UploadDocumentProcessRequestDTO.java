package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.documents.entity;

import java.io.InputStream;

import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.core.MediaType;

import lombok.Getter;
import lombok.Setter;

import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;

@Getter
@Setter
public class UploadDocumentProcessRequestDTO {
    @FormParam("document")
    @PartType(MediaType.APPLICATION_OCTET_STREAM)
    private InputStream attachment;
    @RestForm
    @PartType(MediaType.APPLICATION_JSON)
    private ProcessRequestDTO<CreateAttachmentDTO> payload;
}
