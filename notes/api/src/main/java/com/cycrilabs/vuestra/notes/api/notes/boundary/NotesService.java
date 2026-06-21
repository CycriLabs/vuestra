package com.cycrilabs.vuestra.notes.api.notes.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface NotesService {
    NoteDTO create(CreateNoteDTO note);

    ListDTO<NoteDTO> readAll(PageRequestDTO pageRequest);

    NoteDTO read(UUID id) throws DataNotFoundException;

    void update(UUID id, UpdateNoteDTO note) throws DataNotFoundException;

    void delete(UUID id) throws DataNotFoundException;

    ListDTO<NoteDTO> readNotesForBusinessEntity(String businessModule, String businessType,
            String businessIdentifier, PageRequestDTO pageRequest);
}
