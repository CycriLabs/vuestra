package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.institutions.entity.CreateInstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.InstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.UpdateInstitutionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

public interface InstitutionsCommandService {
    ProcessResponseDTO<InstitutionDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateInstitutionDTO> payload);

    ProcessResponseDTO<Void> update(final UUID id,
            final @NotNull @Valid ProcessRequestDTO<UpdateInstitutionDTO> payload);
}
