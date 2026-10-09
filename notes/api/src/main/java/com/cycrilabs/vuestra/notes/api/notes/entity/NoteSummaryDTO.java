package com.cycrilabs.vuestra.notes.api.notes.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Lightweight representation of a note used in lists. Does not contain the content or the body
 * of the note, but an excerpt of its plain text.
 */
@Getter
@Setter
@NoArgsConstructor
public class NoteSummaryDTO extends BaseDTO {
    private UUID id;
    private String name;
    private NoteType type;
    private NoteStatus status;
    private UUID notebookId;
    private boolean pinned;
    private List<String> tags = new ArrayList<>();
    private LocalDateTime expiresAt;
    private String businessModule;
    private String businessType;
    private String businessIdentifier;
    /**
     * Up to 240 characters of the plain text of the note. If a search was requested, the excerpt
     * is a window around the first match.
     */
    private String excerpt;
    /**
     * Last time the current user visited the note, if ever.
     */
    private LocalDateTime lastVisited;
}
