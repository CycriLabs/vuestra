package com.cycrilabs.vuestra.notes.api.notes.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

/**
 * Filter for note summaries. All criteria are optional and combined with AND.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class NotesFilterRequestDTO extends PageRequestDTO {
    /**
     * Words that each must be contained in the name, the plain text or a tag of the note.
     */
    private String search;
    private UUID notebookId;
    /**
     * If true, only notes without notebook are returned.
     */
    private Boolean inbox;
    private String tag;
    private NoteType type;
    private Boolean pinned;
    /**
     * Status of the notes; defaults to {@link NoteStatus#ACTIVE}.
     */
    private NoteStatus status;
    /**
     * If true, only notes with an expiry are returned; if false, only notes without one.
     */
    private Boolean scratch;
    /**
     * If true (default), only notes not attached to a business entity are returned.
     */
    private Boolean standalone;
}
