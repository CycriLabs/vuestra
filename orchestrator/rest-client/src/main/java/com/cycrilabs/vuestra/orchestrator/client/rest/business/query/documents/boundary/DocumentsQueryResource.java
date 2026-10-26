package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.documents.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatisticsDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentVersionDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.TagDTO;
import com.cycrilabs.vuestra.attachments.api.folders.entity.DocumentFolderDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.documents.entity.DocumentsFilterParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DocumentsQueryResource {
    /**
     * List the documents matching the filter.
     */
    @GET
    ListDTO<AttachmentDTO> readAll(@BeanParam @Valid final DocumentsFilterParamDTO filter);

    /**
     * List all folders ordered by name.
     */
    @GET
    @Path("folders")
    ListDTO<DocumentFolderDTO> readFolders();

    /**
     * Count the tags of the documents that are not deleted, most used first.
     */
    @GET
    @Path("tags")
    ListDTO<TagDTO> readTags();

    /**
     * Figures of the documents: count, size, by status and by document type.
     */
    @GET
    @Path("statistics")
    AttachmentStatisticsDTO readStatistics();

    @GET
    @Path("{id}")
    AttachmentDTO read(@PathParam("id") final UUID id);

    /**
     * Download the current content of the document.
     */
    @GET
    @Path("{id}/download")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    Response download(@PathParam("id") final UUID id);

    /**
     * List the previous versions of the document, newest first.
     */
    @GET
    @Path("{id}/versions")
    ListDTO<AttachmentVersionDTO> readVersions(@PathParam("id") final UUID id);

    /**
     * Download the content of a previous version of the document.
     */
    @GET
    @Path("{id}/versions/{version}/download")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    Response downloadVersion(@PathParam("id") final UUID id,
            @PathParam("version") final int version);
}
