package com.cycrilabs.vuestra.nexus.core.infrastructure.audit.entity;

import lombok.Getter;
import lombok.Setter;

import dev.langchain4j.model.chat.response.ChatResponse;

@Getter
@Setter
public class AuditDTO {
    private ChatResponse result;

    public AuditDTO( final ChatResponse response) {
        this.result = response;
    }
}
