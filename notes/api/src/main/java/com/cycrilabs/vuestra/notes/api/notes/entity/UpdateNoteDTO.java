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
    private String content;
    private NoteStatus status;
    private String businessModule;
    private String businessType;
    private String businessIdentifier;
    private UUID notebookId;
    /**
     * If set, the note is removed from its notebook (moved to the inbox).
     */
    private boolean clearNotebook;
    private Boolean pinned;
    /**
     * New tags of the note; {@code null} keeps the tags, an empty list removes all tags.
     */
    private List<String> tags;
    private String body;
    private String plainText;
    private LocalDateTime expiresAt;
    /**
     * If set, the expiry of the note is removed.
     */
    private boolean clearExpiry;
    private NoteType type;
}
