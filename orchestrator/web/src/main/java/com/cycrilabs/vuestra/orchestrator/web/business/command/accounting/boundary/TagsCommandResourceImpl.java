package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.tags.entity.CreateTagDTO;
import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.accounting.api.tags.entity.UpdateTagDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.TagsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.TagsCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class TagsCommandResourceImpl implements TagsCommandResource {
    private final TagsCommandService service;

    @Override
    public ProcessResponseDTO<TagDTO> create(final ProcessRequestDTO<CreateTagDTO> request) {
        return service.create(request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID id,
            final ProcessRequestDTO<UpdateTagDTO> request) {
        return service.update(id, request);
    }
}
