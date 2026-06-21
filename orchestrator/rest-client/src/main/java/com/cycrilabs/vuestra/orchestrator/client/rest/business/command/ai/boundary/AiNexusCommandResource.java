package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.ai.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.nexus.api.accounting.entity.ChatRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.ai.entity.ChatResponseDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AiNexusCommandResource {
    @POST
    ChatResponseDTO chat(@Valid @NotNull final ChatRequestDTO request);
}
