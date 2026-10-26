package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.documents.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UpdateDocumentDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.documents.entity.UploadDocumentProcessRequestDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DocumentsCommandResource {
    /**
     * Upload a document. It is created as a draft.
     */
    @POST
    @Path("upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    ProcessResponseDTO<AttachmentDTO> uploadDocument(
            @NotNull final UploadDocumentProcessRequestDTO payload);

    /**
     * Update the meta data, the folder or the status of a document.
     */
    @PATCH
    @Path("{id}")
    ProcessResponseDTO<AttachmentDTO> update(@PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateDocumentDTO> request);

    /**
     * Move a document to the trash. It can be restored by changing its status to
     * {@code RECOVERED}.
     */
    @DELETE
    @Path("{id}")
    ProcessResponseDTO<Void> delete(@PathParam("id") final UUID id);
}
