package com.cycrilabs.vuestra.nexus.core.infrastructure.audit.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

import dev.langchain4j.model.output.FinishReason;

@Getter
@Setter
@Entity
@Table(name = "audits")
public class Audit extends BaseEntity {
    @NotBlank
    private String interfaceName;
    @NotBlank
    private String methodName;
    private int inputTokenCount;
    private int outputTokenCount;
    private int totalTokenCount;
    @Enumerated(EnumType.STRING)
    private FinishReason finishReason;
}
