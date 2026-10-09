package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notes.entity;

import java.util.UUID;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteStatus;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteType;

/**
 * Query parameters for listing and searching note summaries. All parameters are optional and
 * combined with AND. Without any parameter, the active, non-expired standalone notes visible to
 * the current user are returned.
 * <p>
 * The summaries can be sorted by {@code name}, {@code created} and {@code updated}; without
 * {@code $sort}, pinned notes come first, then the most recently updated ones.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class NotesFilterParamDTO extends ListRequestParamDTO {
    /**
     * Words separated by whitespace that each must be contained (case-insensitive) in the name,
     * the plain text or a tag of the note.
     */
    @QueryParam("search")
    private String search;
    /**
     * Only notes filed in this notebook are returned; notes of sub-notebooks are not included.
     * Ignored if {@link #inbox} is {@code true}.
     */
    @QueryParam("notebookId")
    private UUID notebookId;
    /**
     * If {@code true}, only notes without notebook (the inbox) are returned.
     */
    @QueryParam("inbox")
    private Boolean inbox;
    /**
     * Only notes with this tag are returned; the tag is normalized (e.g. a leading {@code #} is
     * removed).
     */
    @QueryParam("tag")
    private String tag;
    /**
     * Only notes of this type are returned.
     */
    @QueryParam("type")
    private NoteType type;
    /**
     * If {@code true}, only pinned notes are returned; if {@code false}, only notes that are not
     * pinned.
     */
    @QueryParam("pinned")
    private Boolean pinned;
    /**
     * Status of the returned notes; defaults to {@link NoteStatus#ACTIVE}. Use
     * {@link NoteStatus#ARCHIVED} for the archive and {@link NoteStatus#DELETED} for the trash.
     */
    @QueryParam("status")
    private NoteStatus status;
    /**
     * If {@code true}, only scratch notes (notes with an expiry) are returned; if {@code false},
     * only notes without expiry.
     */
    @QueryParam("scratch")
    private Boolean scratch;
    /**
     * If {@code true} (default), only standalone notes are returned; if {@code false}, notes
     * attached to a business entity (e.g. a transaction) are included as well.
     */
    @QueryParam("standalone")
    private Boolean standalone;
}
