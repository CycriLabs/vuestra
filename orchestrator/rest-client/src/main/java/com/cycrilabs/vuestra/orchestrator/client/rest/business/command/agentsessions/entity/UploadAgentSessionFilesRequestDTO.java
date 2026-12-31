package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.agentsessions.entity;

import java.util.List;

import jakarta.ws.rs.core.MediaType;

import lombok.Getter;
import lombok.Setter;

import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import com.cycrilabs.vuestra.agentsessions.api.files.entity.StoreAgentSessionFilesDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;

@Getter
@Setter
public class UploadAgentSessionFilesRequestDTO {
    /**
     * The contents, in the order of their descriptions in the payload; the names and content types
     * of the parts are ignored.
     */
    @RestForm("files")
    private List<FileUpload> files;
    @RestForm
    @PartType(MediaType.APPLICATION_JSON)
    private ProcessRequestDTO<StoreAgentSessionFilesDTO> payload;
}
