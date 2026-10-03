package com.cycrilabs.vuestra.notes.core.notes.control;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.notes.api.notes.boundary.NotesService;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteStatus;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;
import com.cycrilabs.vuestra.notes.core.notes.boundary.NotesRepository;
import com.cycrilabs.vuestra.notes.core.notes.entity.Note;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class NotesServiceImpl implements NotesService {
    private final NotesRepository repository;
    private final NoteMapper mapper;

    @Override
    public NoteDTO create(final CreateNoteDTO payload) {
        final Note entity = mapper.fromDTO(payload);
        repository.persist(entity);
        return mapper.toDTO(entity);
    }

    @Override
    public ListDTO<NoteDTO> readAll(final PageRequestDTO listRequestParam) {
        final List<NoteDTO> result =
                repository.findAll(listRequestParam.getTop(), listRequestParam.getSkip())
                        .map(mapper::toDTO)
                        .toList();
        final Long count = repository.count();
        return new ListDTO<>(result, count);
    }

    @Override
    public NoteDTO read(final UUID id) throws DataNotFoundException {
        final Note entity = repository.findById(id);
        return mapper.toDTO(entity);
    }

    @Override
    public void update(final UUID id, final UpdateNoteDTO payload) throws DataNotFoundException {
        final Note entity = repository.findById(id);
        mapper.patchDTO(payload, entity);
    }

    @Override
    public void delete(final UUID id) throws DataNotFoundException {
        final Note entity = repository.findById(id);
        entity.setStatus(NoteStatus.DELETED);
    }

    @Override
    public ListDTO<NoteDTO> readNotesForBusinessEntity(final String businessModule,
            final String businessType, final String businessIdentifier,
            final PageRequestDTO listRequestParam) {
        final List<NoteDTO> result = repository.findAllForBusinessEntity(businessModule,
                        businessType, businessIdentifier, listRequestParam.getTop(),
                        listRequestParam.getSkip())
                .map(mapper::toDTO)
                .toList();
        final Long count = repository.countForBusinessEntity(businessModule, businessType,
                businessIdentifier);
        return new ListDTO<>(result, count);
    }
}
