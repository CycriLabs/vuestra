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

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class NotesFilterParamDTO extends ListRequestParamDTO {
    @QueryParam("search")
    private String search;
    @QueryParam("notebookId")
    private UUID notebookId;
    @QueryParam("inbox")
    private Boolean inbox;
    @QueryParam("tag")
    private String tag;
    @QueryParam("type")
    private NoteType type;
    @QueryParam("pinned")
    private Boolean pinned;
    @QueryParam("status")
    private NoteStatus status;
    @QueryParam("scratch")
    private Boolean scratch;
    @QueryParam("standalone")
    private Boolean standalone;
}
