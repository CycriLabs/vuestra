package com.cycrilabs.vuestra.orchestrator.web.business.command.ai.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.nexus.api.accounting.entity.ChatRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.ai.boundary.AiNexusCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.ai.entity.ChatResponseDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.ai.boundary.AiNexusCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class AiNexusCommandResourceImpl implements AiNexusCommandResource {
    private final AiNexusCommandService service;

    @Override
    public ChatResponseDTO chat(final ChatRequestDTO request) {
        return service.chat(request);
    }
}
