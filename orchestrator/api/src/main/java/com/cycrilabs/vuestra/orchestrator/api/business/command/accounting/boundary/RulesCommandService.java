package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.rules.entity.ApplyRuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleApplicationResultDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.SaveRuleDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

public interface RulesCommandService {
    ProcessResponseDTO<RuleDTO> create(
            @NotNull @Valid final ProcessRequestDTO<SaveRuleDTO> payload);

    ProcessResponseDTO<RuleDTO> update(final UUID id,
            @NotNull @Valid final ProcessRequestDTO<SaveRuleDTO> payload);

    ProcessResponseDTO<Void> delete(final UUID id,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> payload);

    ProcessResponseDTO<RuleApplicationResultDTO> apply(final UUID id,
            @NotNull @Valid final ProcessRequestDTO<ApplyRuleDTO> payload);
}
