package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.valuations.entity.CreateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconcileAccountDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconciliationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.UpdateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

public interface AccountValuationsCommandService {
    ProcessResponseDTO<ValuationDTO> create(final UUID accountId,
            @NotNull @Valid final ProcessRequestDTO<CreateValuationDTO> payload);

    ProcessResponseDTO<Void> update(final UUID accountId, final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateValuationDTO> payload);

    ProcessResponseDTO<Void> delete(final UUID accountId, final UUID id,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> payload);

    ProcessResponseDTO<ReconciliationDTO> reconcile(final UUID accountId,
            @NotNull @Valid final ProcessRequestDTO<ReconcileAccountDTO> payload);
}
