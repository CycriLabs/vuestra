package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.entity;

import jakarta.ws.rs.core.MediaType;

import lombok.Getter;
import lombok.Setter;

import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.AttachReceiptDTO;

@Getter
@Setter
public class AttachReceiptProcessRequestDTO {
    /**
     * The receipt; its name and content type become the original name and MIME type of the
     * attachment.
     */
    @RestForm("receipt")
    private FileUpload receipt;
    @RestForm
    @PartType(MediaType.APPLICATION_JSON)
    private ProcessRequestDTO<AttachReceiptDTO> payload;
}
