package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.institutions.entity.CreateInstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.InstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.UpdateInstitutionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.InstitutionsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateInstitutionProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateInstitutionProcess;

@RequiredArgsConstructor
@RequestScoped
public class InstitutionsCommandServiceImpl implements InstitutionsCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<InstitutionDTO> create(
            final ProcessRequestDTO<CreateInstitutionDTO> request) {
        return processStarter.startProcess(CreateInstitutionProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID id,
            final ProcessRequestDTO<UpdateInstitutionDTO> request) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(UpdateInstitutionProcess.class, request, variables);
    }
}
