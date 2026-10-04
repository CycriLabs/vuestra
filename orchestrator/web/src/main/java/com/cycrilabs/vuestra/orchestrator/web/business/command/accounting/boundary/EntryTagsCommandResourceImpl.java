package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.AddTagDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.EntryTagsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.EntryTagsCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class EntryTagsCommandResourceImpl implements EntryTagsCommandResource {
    private final EntryTagsCommandService service;

    @Override
    public ProcessResponseDTO<Void> add(final UUID entryId,
            final ProcessRequestDTO<AddTagDTO> request) {
        return service.add(entryId, request);
    }

    @Override
    public ProcessResponseDTO<Void> remove(final UUID entryId, final UUID tagId,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return service.remove(entryId, tagId, request);
    }
}
