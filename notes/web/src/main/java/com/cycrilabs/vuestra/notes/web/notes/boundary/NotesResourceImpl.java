package com.cycrilabs.vuestra.notes.web.notes.boundary;

import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.notes.api.notes.boundary.NotesService;
import com.cycrilabs.vuestra.notes.api.notes.entity.CreateNoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.UpdateNoteDTO;
import com.cycrilabs.vuestra.notes.client.rest.notes.boundary.NotesResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class NotesResourceImpl implements NotesResource {
    private final NotesService controller;

    @Override
    public NoteDTO create(final CreateNoteDTO note) {
        return controller.create(note);
    }

    @Override
    public ListDTO<NoteDTO> read(final ListRequestParamDTO listRequestParam) {
        return controller.readAll(PageRequestDTO.builder()
                .top(listRequestParam.getTop())
                .skip(listRequestParam.getSkip())
                .sort(listRequestParam.getSort()
                        .stream()
                        .map(sort -> SortRequestDTO.builder()
                                .field(sort.getField())
                                .order(sort.getOrder())
                                .build())
                        .collect(Collectors.toSet()))
                .build());
    }

    @Override
    public NoteDTO read(final UUID id) {
        try {
            return controller.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response update(final UUID id, final UpdateNoteDTO note) {
        try {
            controller.update(id, note);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response delete(final UUID id) {
        try {
            controller.delete(id);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public ListDTO<NoteDTO> readNotesForEntity(final String businessModule,
            final String businessType, final String businessIdentifier,
            final ListRequestParamDTO listRequestParam) {
        return controller.readNotesForBusinessEntity(businessModule, businessType,
                businessIdentifier, PageRequestDTO.builder()
                        .top(listRequestParam.getTop())
                        .skip(listRequestParam.getSkip())
                        .sort(listRequestParam.getSort()
                                .stream()
                                .map(sort -> SortRequestDTO.builder()
                                        .field(sort.getField())
                                        .order(sort.getOrder())
                                        .build())
                                .collect(Collectors.toSet()))
                        .build());
    }
}
