package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.merchants.entity.CreateMerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.MerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.UpdateMerchantDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.MerchantsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.MerchantsCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class MerchantsCommandResourceImpl implements MerchantsCommandResource {
    private final MerchantsCommandService service;

    @Override
    public ProcessResponseDTO<MerchantDTO> create(
            final ProcessRequestDTO<CreateMerchantDTO> request) {
        return service.create(request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID id,
            final ProcessRequestDTO<UpdateMerchantDTO> request) {
        return service.update(id, request);
    }
}
