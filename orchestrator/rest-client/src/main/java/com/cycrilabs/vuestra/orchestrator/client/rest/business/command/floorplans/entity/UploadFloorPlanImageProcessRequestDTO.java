package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.entity;

import jakarta.ws.rs.core.MediaType;

import lombok.Getter;
import lombok.Setter;

import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.UploadFloorPlanImageDTO;

@Getter
@Setter
public class UploadFloorPlanImageProcessRequestDTO {
    /**
     * The image; its name becomes the original name of the attachment, its type is detected from
     * the content.
     */
    @RestForm("file")
    private FileUpload file;
    @RestForm
    @PartType(MediaType.APPLICATION_JSON)
    private ProcessRequestDTO<UploadFloorPlanImageDTO> payload;
}
