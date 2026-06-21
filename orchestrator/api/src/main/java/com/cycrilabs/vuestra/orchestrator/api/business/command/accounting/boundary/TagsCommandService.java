package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.tags.entity.CreateTagDTO;
import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.accounting.api.tags.entity.UpdateTagDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

public interface TagsCommandService {
    ProcessResponseDTO<TagDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateTagDTO> payload);

    ProcessResponseDTO<Void> update(final UUID id,
            final @NotNull @Valid ProcessRequestDTO<UpdateTagDTO> payload);
}
