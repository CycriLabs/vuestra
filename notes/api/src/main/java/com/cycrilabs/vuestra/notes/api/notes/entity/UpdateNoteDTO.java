package com.cycrilabs.vuestra.notes.api.notes.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Partial update of a note. Fields that are {@code null} remain unchanged.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateNoteDTO {
    /**
     * Each note can have a name that is freely chosen by the user; {@code null} keeps the name,
     * an empty name is allowed for untitled notes.
     */
    @Size(max = 255)
    private String name;
    private int orderIndex;
    /**
     * HTML content of the note. It is the only content of notes created via business entities
     * (e.g. in transactions) and holds the synthesis of research and the notes of PDF notes.
     */
    private String content;
    private NoteStatus status;
    private String businessModule;
    private String businessType;
    private String businessIdentifier;
    /**
     * Notebook the note is filed in; notes without notebook are shown in the inbox.
     */
    private UUID notebookId;
    /**
     * If set, the note is removed from its notebook (moved to the inbox).
     */
    private boolean clearNotebook;
    /**
     * Pinned notes are listed first and shown in the "Pinned" view.
     */
    private Boolean pinned;
    /**
     * New tags of the note; {@code null} keeps the tags, an empty list removes all tags.
     */
    private List<String> tags;
    /**
     * Opaque (JSON) document owned by the frontend, containing the structured state of the
     * editor of the note {@link #type}, e.g. the blocks of a page or the strokes of a canvas.
     * Notes without body are shown based on their {@link #content}.
     */
    private String body;
    /**
     * Plain text representation of the note used for search and excerpts. Since the backend
     * cannot interpret the {@link #body}, the frontend extracts it (e.g. the text of a canvas or
     * the annotations of a PDF). If not given, it is derived from the HTML content.
     */
    private String plainText;
    private LocalDateTime expiresAt;
    /**
     * If set, the expiry of the note is removed.
     */
    private boolean clearExpiry;
    private NoteType type;
}
