package com.cycrilabs.vuestra.orchestrator.web.business.query.notes.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notes.boundary.NotesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notes.boundary.NotesQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class NotesQueryResourceImpl implements NotesQueryResource {
    private final NotesQueryService service;

    @Override
    public NoteDTO read(final UUID id) {
        try {
            return service.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<NoteDTO> read(final ListRequestParamDTO listRequestParam) {
        return service.read(ListRequestParamMapper.toPageRequest(listRequestParam));
    }

    @Override
    public ListDTO<NoteDTO> readForBusinessEntity(final String businessModule,
            final String businessType, final String businessIdentifier,
            final ListRequestParamDTO listRequestParam) {
        return service.readForBusinessEntity(businessModule, businessType, businessIdentifier,
                ListRequestParamMapper.toPageRequest(listRequestParam));
    }
}
