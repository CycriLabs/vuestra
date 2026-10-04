package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.EntryTagsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.EntryTagsQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class EntryTagsQueryResourceImpl implements EntryTagsQueryResource {
    private final EntryTagsQueryService service;

    @Override
    public ListDTO<TagDTO> read(final UUID entryId) {
        try {
            return service.read(entryId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
