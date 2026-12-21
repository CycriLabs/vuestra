package com.cycrilabs.vuestra.orchestrator.core.business.command.ai.boundary;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.nexus.api.accounting.boundary.AccountingService;
import com.cycrilabs.vuestra.nexus.api.accounting.entity.ChatRequestDTO;
import com.cycrilabs.vuestra.nexus.api.permissions.AiNexusPermissions;
import com.cycrilabs.vuestra.orchestrator.api.business.command.ai.boundary.AiNexusCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.ai.entity.ChatResponseDTO;

@RequiredArgsConstructor
@RequestScoped
public class AiNexusCommandServiceImpl implements AiNexusCommandService {
    private final AccountingService chatService;

    @RolesAllowed(AiNexusPermissions.CHAT_CREATE)
    @Override
    public ChatResponseDTO chat(final ChatRequestDTO request) {
        final String chat = chatService.chat(request);
        return new ChatResponseDTO(chat);
    }
}
