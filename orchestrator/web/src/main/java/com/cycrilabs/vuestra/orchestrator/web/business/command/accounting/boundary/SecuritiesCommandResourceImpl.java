package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.UpdateSecurityDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.SecuritiesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.SecuritiesCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class SecuritiesCommandResourceImpl implements SecuritiesCommandResource {
    private final SecuritiesCommandService service;

    @Override
    public ProcessResponseDTO<SecurityDTO> create(
            final ProcessRequestDTO<CreateSecurityDTO> request) {
        return service.create(request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID id,
            final ProcessRequestDTO<UpdateSecurityDTO> request) {
        return service.update(id, request);
    }

    @Override
    public ProcessResponseDTO<Void> delete(final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return service.delete(id, request);
    }

    @Override
    public ProcessResponseDTO<SecurityPriceDTO> setPrice(final UUID id,
            final ProcessRequestDTO<SetSecurityPriceDTO> request) {
        return service.setPrice(id, request);
    }
}
