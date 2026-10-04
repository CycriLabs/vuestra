package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.rules.entity.ApplyRuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleApplicationResultDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.SaveRuleDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.RulesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.RulesCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class RulesCommandResourceImpl implements RulesCommandResource {
    private final RulesCommandService service;

    @Override
    public ProcessResponseDTO<RuleDTO> create(final ProcessRequestDTO<SaveRuleDTO> request) {
        return service.create(request);
    }

    @Override
    public ProcessResponseDTO<RuleDTO> update(final UUID id,
            final ProcessRequestDTO<SaveRuleDTO> request) {
        return service.update(id, request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return service.delete(id, request);
    }

    @Override
    public ProcessResponseDTO<RuleApplicationResultDTO> apply(final UUID id,
            final ProcessRequestDTO<ApplyRuleDTO> request) {
        return service.apply(id, request);
    }
}
