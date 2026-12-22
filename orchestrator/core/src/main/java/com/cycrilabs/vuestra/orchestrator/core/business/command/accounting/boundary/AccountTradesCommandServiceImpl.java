package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateTradeDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.AccountTradesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateTradeProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.DeleteTradeProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;

@RequiredArgsConstructor
@RequestScoped
public class AccountTradesCommandServiceImpl implements AccountTradesCommandService {
    private final AccountAccess accountAccess;
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<TradeDTO> create(final UUID accountId,
            final ProcessRequestDTO<CreateTradeDTO> request) {
        accountAccess.requireAccount(accountId, Permission.WRITE);
        return processStarter.startProcess(CreateTradeProcess.class, request,
                Map.of(AccountingProcessConstants.ACCOUNT_ID, accountId));
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID accountId, final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        accountAccess.requireEntry(accountId, id, Permission.WRITE);
        return processStarter.startProcess(DeleteTradeProcess.class, request, Map.of(
                AccountingProcessConstants.ACCOUNT_ID, accountId,
                ProcessConstants.ENTITY_ID, id));
    }
}
