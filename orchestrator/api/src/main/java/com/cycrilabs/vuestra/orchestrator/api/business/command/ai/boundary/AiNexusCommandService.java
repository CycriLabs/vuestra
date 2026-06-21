package com.cycrilabs.vuestra.orchestrator.api.business.command.ai.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.nexus.api.accounting.entity.ChatRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.ai.entity.ChatResponseDTO;

public interface AiNexusCommandService {
    ChatResponseDTO chat(@Valid @NotNull final ChatRequestDTO request);
}
