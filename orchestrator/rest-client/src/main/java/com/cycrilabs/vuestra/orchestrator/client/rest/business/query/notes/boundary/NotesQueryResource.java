package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notes.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.TagDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notes.entity.NoteAssetDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notes.entity.NotesFilterParamDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notes.entity.RecentNotesParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface NotesQueryResource {
    /**
     * Get a specific note.
     */
    @GET
    @Path("{id}")
    NoteDTO read(@PathParam("id") final @NotNull UUID id);

    /**
     * List all notes.
     */
    @GET
    ListDTO<NoteDTO> read(@BeanParam @Valid final ListRequestParamDTO listRequestParam);

    /**
     * List all notes attached to a specific business entity.
     */
    @GET
    @Path("{businessModule}/{businessType}/{businessIdentifier}")
    ListDTO<NoteDTO> readForBusinessEntity(
            @PathParam("businessModule") final String businessModule,
            @PathParam("businessType") final String businessType,
            @PathParam("businessIdentifier") final String businessIdentifier,
            @BeanParam @Valid final ListRequestParamDTO listRequestParam);

    /**
     * List and search summaries of the notes visible to the current user.
     */
    @GET
    @Path("summaries")
    ListDTO<NoteSummaryDTO> readSummaries(@BeanParam @Valid final NotesFilterParamDTO filter);

    /**
     * List the notes most recently visited by the current user.
     */
    @GET
    @Path("recent")
    ListDTO<NoteSummaryDTO> readRecent(@BeanParam @Valid final RecentNotesParamDTO params);

    /**
     * List the tags of the current user's notes with their usage count.
     */
    @GET
    @Path("tags")
    ListDTO<TagDTO> readTags();

    /**
     * List the notes linking to a specific note.
     */
    @GET
    @Path("{id}/backlinks")
    ListDTO<NoteSummaryDTO> readBacklinks(@PathParam("id") final @NotNull UUID id);

    /**
     * List the versions of a note, newest first.
     */
    @GET
    @Path("{id}/versions")
    ListDTO<NoteVersionSummaryDTO> readVersions(@PathParam("id") final @NotNull UUID id);

    /**
     * Get a specific version of a note including its content.
     */
    @GET
    @Path("{id}/versions/{versionId}")
    NoteVersionDTO readVersion(@PathParam("id") final @NotNull UUID id,
            @PathParam("versionId") final @NotNull UUID versionId);

    /**
     * List the files stored for a note.
     */
    @GET
    @Path("{id}/assets")
    ListDTO<NoteAssetDTO> readAssets(@PathParam("id") final @NotNull UUID id);

    /**
     * Download a file stored for a note.
     */
    @GET
    @Path("assets/{assetId}/download")
    @Produces(MediaType.WILDCARD)
    Response downloadAsset(@PathParam("assetId") final @NotNull UUID assetId);
}
