package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.merchants.entity.CreateMerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.MerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.UpdateMerchantDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

public interface MerchantsCommandService {
    ProcessResponseDTO<MerchantDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateMerchantDTO> payload);

    ProcessResponseDTO<Void> update(final UUID id,
            final @NotNull @Valid ProcessRequestDTO<UpdateMerchantDTO> payload);
}
