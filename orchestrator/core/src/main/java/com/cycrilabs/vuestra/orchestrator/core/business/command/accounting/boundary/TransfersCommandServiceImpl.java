package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransferTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.ConfirmTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.LinkTransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.MatchTransfersDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.TransfersCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.ConfirmTransferProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateTransferProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.LinkTransferProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.MatchTransfersProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.RejectTransferProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class TransfersCommandServiceImpl implements TransfersCommandService {
    private final AccountAccess accountAccess;
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<TransferDTO> create(
            final ProcessRequestDTO<TransferTransactionDTO> request) {
        final TransferTransactionDTO payload = request.getData();
        requireIfGiven(payload == null ? null : payload.getFromAccountId(),
                accountAccess::requireAccount);
        requireIfGiven(payload == null ? null : payload.getToAccountId(),
                accountAccess::requireAccount);
        return processStarter.startProcess(CreateTransferProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<TransferDTO> link(final ProcessRequestDTO<LinkTransferDTO> request) {
        final LinkTransferDTO payload = request.getData();
        requireIfGiven(payload == null ? null : payload.getOutflowTransactionId(),
                accountAccess::requireEntry);
        requireIfGiven(payload == null ? null : payload.getInflowTransactionId(),
                accountAccess::requireEntry);
        return processStarter.startProcess(LinkTransferProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<ListDTO<TransferDTO>> match(
            final ProcessRequestDTO<MatchTransfersDTO> request) {
        return processStarter.startProcess(MatchTransfersProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<Void> confirm(final UUID id,
            final ProcessRequestDTO<ConfirmTransferDTO> request) {
        accountAccess.requireTransfer(id, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(ConfirmTransferProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<Void> reject(final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        accountAccess.requireTransfer(id, Permission.WRITE);
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(RejectTransferProcess.class, request, variables);
    }

    /**
     * Require {@link Permission#WRITE} on the entity of a request; a missing ID is left to the
     * validation of the process.
     */
    private static void requireIfGiven(final UUID id,
            final BiConsumer<UUID, Permission> check) {
        if (id != null) {
            check.accept(id, Permission.WRITE);
        }
    }
}
