package com.cycrilabs.vuestra.notes.api.notes.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteVersionDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteVersionSummaryDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NotesFilterRequestDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.TagDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface NotesService {
    NoteDTO create(CreateNoteDTO note);

    ListDTO<NoteDTO> readAll(PageRequestDTO pageRequest);

    /**
     * Reads a note. Standalone notes (without business entity) of other users are not visible
     * and result in a {@link DataNotFoundException}.
     */
    NoteDTO read(UUID id) throws DataNotFoundException;

    void update(UUID id, UpdateNoteDTO note) throws DataNotFoundException;

    void delete(UUID id) throws DataNotFoundException;

    ListDTO<NoteDTO> readNotesForBusinessEntity(String businessModule, String businessType,
            String businessIdentifier, PageRequestDTO pageRequest);

    /**
     * Reads the notes matching the given filter. Instead of the full content and body, the
     * summaries contain a short excerpt of the plain text, highlighting the search words if
     * any.
     */
    ListDTO<NoteSummaryDTO> readSummaries(NotesFilterRequestDTO filter);

    /**
     * Reads the notes most recently visited by the current user.
     */
    ListDTO<NoteSummaryDTO> readRecent(PageRequestDTO pageRequest);

    /**
     * Reads the tags of the active standalone notes of the current user.
     */
    ListDTO<TagDTO> readTags();

    /**
     * Reads the notes linking to the given note.
     */
    ListDTO<NoteSummaryDTO> readBacklinks(UUID id) throws DataNotFoundException;

    /**
     * Records a visit of the current user on the given note.
     */
    void visit(UUID id) throws DataNotFoundException;

    ListDTO<NoteVersionSummaryDTO> readVersions(UUID id) throws DataNotFoundException;

    NoteVersionDTO readVersion(UUID id, UUID versionId) throws DataNotFoundException;

    NoteVersionSummaryDTO createVersion(UUID id, CreateNoteVersionDTO version)
            throws DataNotFoundException;

    NoteDTO restoreVersion(UUID id, UUID versionId) throws DataNotFoundException;
}
