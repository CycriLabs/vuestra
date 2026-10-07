package com.cycrilabs.vuestra.notes.api.notes.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class NoteDTO extends BaseDTO {
    /**
     * Internal unique identifier of the note. Can be used to reference the note in the
     * system.
     */
    private UUID id;
    /**
     * Each note can have a name that is freely chosen by the user.
     */
    private String name;
    private int orderIndex;
    private String content;
    private NoteStatus status;
    private String businessModule;
    private String businessType;
    private String businessIdentifier;
    private NoteType type;
    private UUID notebookId;
    private boolean pinned;
    /**
     * Normalized tags of the note, sorted alphabetically.
     */
    private List<String> tags = new ArrayList<>();
    /**
     * Opaque (JSON) document owned by the frontend, e.g. the state of a canvas.
     */
    private String body;
    /**
     * Point in time after which the note is moved to the trash automatically (scratch notes).
     */
    private LocalDateTime expiresAt;
    /**
     * IDs of the notes this note links to, extracted from the content and the body.
     */
    private List<UUID> linkedNoteIds = new ArrayList<>();
}
