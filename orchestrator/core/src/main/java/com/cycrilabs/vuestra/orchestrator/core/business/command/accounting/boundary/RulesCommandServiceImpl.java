package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.rules.entity.ApplyRuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleApplicationResultDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.SaveRuleDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.RulesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.ApplyRuleProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateRuleProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.DeleteRuleProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateRuleProcess;

@RequiredArgsConstructor
@RequestScoped
public class RulesCommandServiceImpl implements RulesCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<RuleDTO> create(final ProcessRequestDTO<SaveRuleDTO> request) {
        return processStarter.startProcess(CreateRuleProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<RuleDTO> update(final UUID id,
            final ProcessRequestDTO<SaveRuleDTO> request) {
        return processStarter.startProcess(UpdateRuleProcess.class, request,
                Map.of(ProcessConstants.ENTITY_ID, id));
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return processStarter.startProcess(DeleteRuleProcess.class, request,
                Map.of(ProcessConstants.ENTITY_ID, id));
    }

    @Override
    public ProcessResponseDTO<RuleApplicationResultDTO> apply(final UUID id,
            final ProcessRequestDTO<ApplyRuleDTO> request) {
        return processStarter.startProcess(ApplyRuleProcess.class, request,
                Map.of(ProcessConstants.ENTITY_ID, id));
    }
}
