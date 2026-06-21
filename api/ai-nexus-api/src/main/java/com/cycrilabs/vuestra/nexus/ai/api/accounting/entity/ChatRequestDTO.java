package com.cycrilabs.vuestra.nexus.ai.api.accounting.entity;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

import io.quarkus.runtime.annotations.RegisterForReflection;

@Getter
@Setter
@RegisterForReflection
public class ChatRequestDTO {
    @NotBlank
    private String userMessage;
    @NotBlank
    private String systemMessage;
}
