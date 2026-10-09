package com.cycrilabs.vuestra.orchestrator.api.business.query.notes.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A file (e.g. image or PDF) stored for a note.
 */
@Getter
@Setter
@NoArgsConstructor
public class NoteAssetDTO {
    /**
     * ID of the underlying attachment.
     */
    private UUID id;
    private UUID noteId;
    private String fileName;
    private String mimeType;
    private long size;
    private LocalDateTime created;
}
