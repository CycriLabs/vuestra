package com.cycrilabs.vuestra.notes.core.notes.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Last visit of a user (the creator of the visit) on a note.
 */
@Getter
@Setter
@Entity
@Table(name = "note_visits")
public class NoteVisit extends BaseEntity {
    @NotNull
    private UUID noteId;
    @NotNull
    private LocalDateTime visited;
}
