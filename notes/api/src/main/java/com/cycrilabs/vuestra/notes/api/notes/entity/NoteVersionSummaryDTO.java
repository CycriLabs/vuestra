package com.cycrilabs.vuestra.notes.api.notes.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class NoteVersionSummaryDTO extends BaseDTO {
    private UUID id;
    private UUID noteId;
    private NoteVersionKind kind;
    private String label;
    /**
     * Name of the note at the time the version was taken.
     */
    private String name;
    /**
     * Size of the version in characters (content and body).
     */
    private long size;
}
