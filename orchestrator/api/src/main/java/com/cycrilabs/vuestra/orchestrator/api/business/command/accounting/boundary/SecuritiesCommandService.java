package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SyncSecurityPricesDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.UpdateSecurityDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

public interface SecuritiesCommandService {
    ProcessResponseDTO<SecurityDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateSecurityDTO> payload);

    ProcessResponseDTO<Void> update(final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateSecurityDTO> payload);

    ProcessResponseDTO<Void> delete(final UUID id,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> payload);

    ProcessResponseDTO<SecurityPriceDTO> setPrice(final UUID id,
            @NotNull @Valid final ProcessRequestDTO<SetSecurityPriceDTO> payload);

    ProcessResponseDTO<SecurityPriceSyncDTO> synchronizePrices(
            @NotNull @Valid final ProcessRequestDTO<SyncSecurityPricesDTO> payload);
}
