package com.cycrilabs.vuestra.api.composition.api.business.command.ai.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.api.composition.api.business.command.ai.entity.ChatResponseDTO;
import com.cycrilabs.vuestra.nexus.ai.api.accounting.entity.ChatRequestDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AiNexusCommandResource {
    @POST
    ChatResponseDTO chat(@Valid @NotNull final ChatRequestDTO request);
}
