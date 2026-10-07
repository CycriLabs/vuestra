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
    private UUID notebookId;
    private boolean pinned;
    private List<String> tags = new ArrayList<>();
    private String body;
    /**
     * Plain text representation of the note used for search and excerpts. If not given, it is
     * derived from the HTML content.
     */
    private String plainText;
    private LocalDateTime expiresAt;
}
