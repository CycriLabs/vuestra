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
import com.cycrilabs.vuestra.attachments.api.folders.entity.CreateDocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.DocumentFolderDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.UpdateDocumentFolderDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.UpdateDocumentDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.documents.entity.UploadDocumentProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.documents.entity.UploadDocumentVersionRequestDTO;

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

    /**
     * Upload new content of a document; the current content is kept as previous version.
     */
    @POST
    @Path("{id}/versions")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    ProcessResponseDTO<AttachmentDTO> uploadVersion(@PathParam("id") final UUID id,
            @NotNull final UploadDocumentVersionRequestDTO payload);

    /**
     * Make the content of a previous version current again. It becomes a new version; the current
     * content and the restored version are kept as previous versions. A request body is not
     * required; if given, it is ignored.
     */
    @POST
    @Path("{id}/versions/{version}/restore")
    ProcessResponseDTO<AttachmentDTO> restoreVersion(@PathParam("id") final UUID id,
            @PathParam("version") final int version);

    /**
     * Create a folder.
     */
    @POST
    @Path("folders")
    ProcessResponseDTO<DocumentFolderDTO> createFolder(
            @NotNull @Valid final ProcessRequestDTO<CreateDocumentFolderDTO> request);

    /**
     * Rename or move a folder.
     */
    @PATCH
    @Path("folders/{id}")
    ProcessResponseDTO<DocumentFolderDTO> updateFolder(@PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateDocumentFolderDTO> request);

    /**
     * Delete a folder. Its documents and subfolders are moved to its parent.
     */
    @DELETE
    @Path("folders/{id}")
    ProcessResponseDTO<Void> deleteFolder(@PathParam("id") final UUID id);
}
