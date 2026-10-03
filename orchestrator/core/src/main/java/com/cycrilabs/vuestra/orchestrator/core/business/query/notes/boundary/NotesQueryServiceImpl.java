package com.cycrilabs.vuestra.orchestrator.core.business.query.notes.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notes.api.notes.boundary.NotesService;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notes.boundary.NotesQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class NotesQueryServiceImpl implements NotesQueryService {
    private final NotesService notesService;

    @Override
    public NoteDTO read(final UUID id) throws DataNotFoundException {
        return notesService.read(id);
    }

    @Override
    public ListDTO<NoteDTO> read(final PageRequestDTO pageRequest) {
        return notesService.readAll(pageRequest);
    }

    @Override
    public ListDTO<NoteDTO> readForBusinessEntity(final String businessModule,
            final String businessType, final String businessIdentifier,
            final PageRequestDTO pageRequest) {
        return notesService.readNotesForBusinessEntity(businessModule, businessType,
                businessIdentifier, pageRequest);
    }
}
