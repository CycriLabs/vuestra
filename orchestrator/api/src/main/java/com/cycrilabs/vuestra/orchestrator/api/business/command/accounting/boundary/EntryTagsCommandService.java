package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.AddTagDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

public interface EntryTagsCommandService {
    ProcessResponseDTO<Void> add(final UUID entryId,
            @NotNull @Valid final ProcessRequestDTO<AddTagDTO> payload);

    ProcessResponseDTO<Void> remove(final UUID entryId, final UUID tagId,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> payload);
}
