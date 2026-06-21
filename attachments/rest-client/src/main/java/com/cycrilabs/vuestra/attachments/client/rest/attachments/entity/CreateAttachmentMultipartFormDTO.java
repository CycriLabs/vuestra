package com.cycrilabs.vuestra.attachments.client.rest.attachments.entity;

import java.io.InputStream;

import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.core.MediaType;

import lombok.Getter;
import lombok.Setter;

import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;

@Getter
@Setter
public class CreateAttachmentMultipartFormDTO {
    @FormParam("attachment")
    @PartType(MediaType.APPLICATION_OCTET_STREAM)
    private InputStream attachment;
    @RestForm
    @PartType(MediaType.APPLICATION_JSON)
    private CreateAttachmentDTO payload;
}
