package com.cycrilabs.vuestra.orchestrator.api.business.query.notes.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface NotesQueryService {
    NoteDTO read(@NotNull final UUID id) throws DataNotFoundException;

    ListDTO<NoteDTO> read(final PageRequestDTO pageRequest);

    ListDTO<NoteDTO> readForBusinessEntity(final String businessModule, final String businessType,
            final String businessIdentifier, final PageRequestDTO pageRequest);
}
