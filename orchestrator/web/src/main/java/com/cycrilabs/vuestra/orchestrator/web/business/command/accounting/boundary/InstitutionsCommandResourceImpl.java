package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.institutions.entity.CreateInstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.InstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.UpdateInstitutionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.InstitutionsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.InstitutionsCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class InstitutionsCommandResourceImpl implements InstitutionsCommandResource {
    private final InstitutionsCommandService service;

    @Override
    public ProcessResponseDTO<InstitutionDTO> create(
            final ProcessRequestDTO<CreateInstitutionDTO> request) {
        return service.create(request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID id,
            final ProcessRequestDTO<UpdateInstitutionDTO> request) {
        return service.update(id, request);
    }
}
