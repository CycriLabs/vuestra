package com.cycrilabs.vuestra.notes.api.notes.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateNoteDTO {
    /**
     * Each note can have a name that is freely chosen by the user. An empty name is allowed
     * for untitled notes.
     */
    @NotNull
    @Size(max = 255)
    private String name;
    private int orderIndex;
    /**
     * HTML content of the note. It is the only content of notes created via business entities
     * (e.g. in transactions) and holds the synthesis of research and the notes of PDF notes.
     */
    private String content;
    @NotNull
    private NoteStatus status;
    private String businessModule;
    private String businessType;
    private String businessIdentifier;
    /**
     * Type of the note; defaults to {@link NoteType#PAGE} if not given.
     */
    private NoteType type;
    /**
     * Notebook the note is filed in; notes without notebook are shown in the inbox.
     */
    private UUID notebookId;
    /**
     * Pinned notes are listed first and shown in the "Pinned" view.
     */
    private boolean pinned;
    private List<String> tags = new ArrayList<>();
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
}
