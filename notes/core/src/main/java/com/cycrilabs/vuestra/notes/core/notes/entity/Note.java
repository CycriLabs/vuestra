package com.cycrilabs.vuestra.notes.core.notes.entity;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.BatchSize;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteStatus;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteType;

@Getter
@Setter
@Entity
@Table(name = "notes")
@NamedQuery(name = Note.FIND_ALL,
        query = "SELECT n FROM Note n WHERE n.status <> :" + Note.PARAM_EXCLUDED_STATUS
                + " ORDER BY n.orderIndex, n.id")
@NamedQuery(name = Note.COUNT_ALL,
        query = "SELECT COUNT(n) FROM Note n WHERE n.status <> :" + Note.PARAM_EXCLUDED_STATUS)
public class Note extends BaseEntity {
    public static final String FIND_ALL = "Note.findAll";
    public static final String COUNT_ALL = "Note.countAll";
    public static final String PARAM_EXCLUDED_STATUS = "excludedStatus";

    @NotNull
    private String name;
    private int orderIndex;
    /**
     * HTML content; the only content of notes created via business entities.
     */
    @Column(columnDefinition = "text")
    private String content;
    @NotNull
    @Enumerated(EnumType.STRING)
    private NoteStatus status;
    private String businessModule;
    private String businessType;
    private String businessIdentifier;
    @NotNull
    @Enumerated(EnumType.STRING)
    private NoteType type = NoteType.PAGE;
    private UUID notebookId;
    private boolean pinned;
    /**
     * Opaque (JSON) document owned by the frontend with the structured state of the editor of
     * the note type. Notes without body are shown based on their content.
     */
    @Column(columnDefinition = "text")
    private String body;
    /**
     * Plain text of the note used for search and excerpts, extracted by the frontend from the
     * body or derived from the content.
     */
    @Column(columnDefinition = "text")
    private String plainText;
    private LocalDateTime expiresAt;

    @BatchSize(size = 100)
    @ElementCollection
    @CollectionTable(name = "note_tags", joinColumns = @JoinColumn(name = "note_id"))
    @Column(name = "tag", nullable = false, length = 64)
    private Set<String> tags = new LinkedHashSet<>();

    /**
     * IDs of the notes this note links to (outgoing links).
     */
    @BatchSize(size = 100)
    @ElementCollection
    @CollectionTable(name = "note_links", joinColumns = @JoinColumn(name = "source_id"))
    @Column(name = "target_id", nullable = false)
    private Set<UUID> linkedNoteIds = new LinkedHashSet<>();
}
