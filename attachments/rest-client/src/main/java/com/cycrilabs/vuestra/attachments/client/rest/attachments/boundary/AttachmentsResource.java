package com.cycrilabs.vuestra.attachments.client.rest.attachments.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.UpdateAttachmentDTO;
import com.cycrilabs.vuestra.attachments.client.rest.attachments.entity.AttachmentsFilterParamDTO;
import com.cycrilabs.vuestra.attachments.client.rest.attachments.entity.CreateAttachmentMultipartFormDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AttachmentsResource {
    @GET
    ListDTO<AttachmentDTO> readAll(@BeanParam @Valid final AttachmentsFilterParamDTO filter);

    @POST
    @Path("upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    AttachmentDTO upload(CreateAttachmentMultipartFormDTO payload);

    @GET
    @Path("{id}/download")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    Response download(@PathParam("id") final UUID id);

    @PATCH
    @Path("{id}/metadata")
    AttachmentDTO updateMetadata(@PathParam("id") final UUID id, final UpdateAttachmentDTO payload);

    @DELETE
    @Path("{id}")
    Response delete(@PathParam("id") final UUID id);
}
