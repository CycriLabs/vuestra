package com.cycrilabs.vuestra.nexus.core.infrastructure.audit.control;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.nexus.core.infrastructure.audit.entity.AuditDTO;

import dev.langchain4j.observability.api.event.AiServiceResponseReceivedEvent;

@RequiredArgsConstructor
@ApplicationScoped
public class AuditEventObserver {
    private final AuditsController auditsController;

    public void responseFromLLMReceived(@Observes final AiServiceResponseReceivedEvent event) {
        final AuditDTO auditDTO = new AuditDTO(event.response());
        auditsController.store(auditDTO);
    }
}
