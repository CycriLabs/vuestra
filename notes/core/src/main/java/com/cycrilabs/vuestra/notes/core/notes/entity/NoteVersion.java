package com.cycrilabs.vuestra.notes.core.notes.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionKind;

/**
 * Snapshot of the name, content, body and search text of a note.
 */
@Getter
@Setter
@Entity
@Table(name = "note_versions")
public class NoteVersion extends BaseEntity {
    @NotNull
    private UUID noteId;
    @NotNull
    @Enumerated(EnumType.STRING)
    private NoteVersionKind kind;
    private String label;
    @NotNull
    private String name;
    @Column(columnDefinition = "text")
    private String content;
    @Column(columnDefinition = "text")
    private String body;
    /**
     * Search text of the note. {@code null} for versions that were created before it was stored.
     */
    @Column(columnDefinition = "text")
    private String plainText;
}
