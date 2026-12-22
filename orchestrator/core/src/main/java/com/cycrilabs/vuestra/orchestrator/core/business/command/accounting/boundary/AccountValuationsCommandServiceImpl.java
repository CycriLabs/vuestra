package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.valuations.entity.CreateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconcileAccountDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconciliationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.UpdateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.AccountValuationsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateValuationProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.DeleteValuationProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.ReconcileAccountProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateValuationProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;

@RequiredArgsConstructor
@RequestScoped
public class AccountValuationsCommandServiceImpl implements AccountValuationsCommandService {
    private final AccountAccess accountAccess;
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<ValuationDTO> create(final UUID accountId,
            final ProcessRequestDTO<CreateValuationDTO> request) {
        accountAccess.requireAccount(accountId, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.ACCOUNT_ID, accountId)
        );
        return processStarter.startProcess(CreateValuationProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID accountId, final UUID id,
            final ProcessRequestDTO<UpdateValuationDTO> request) {
        accountAccess.requireEntry(accountId, id, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.ACCOUNT_ID, accountId),
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(UpdateValuationProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID accountId, final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        accountAccess.requireEntry(accountId, id, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.ACCOUNT_ID, accountId),
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(DeleteValuationProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<ReconciliationDTO> reconcile(final UUID accountId,
            final ProcessRequestDTO<ReconcileAccountDTO> request) {
        accountAccess.requireAccount(accountId, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.ACCOUNT_ID, accountId)
        );
        return processStarter.startProcess(ReconcileAccountProcess.class, request, variables);
    }
}
