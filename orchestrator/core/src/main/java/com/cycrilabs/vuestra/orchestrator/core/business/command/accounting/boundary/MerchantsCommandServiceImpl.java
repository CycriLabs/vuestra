package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.merchants.entity.CreateMerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.MerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.UpdateMerchantDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.MerchantsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.CreateMerchantProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateMerchantProcess;

@RequiredArgsConstructor
@RequestScoped
public class MerchantsCommandServiceImpl implements MerchantsCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<MerchantDTO> create(
            final ProcessRequestDTO<CreateMerchantDTO> request) {
        return processStarter.startProcess(CreateMerchantProcess.class, request);
    }

    @Override
    public ProcessResponseDTO<Void> update(final UUID id,
            final ProcessRequestDTO<UpdateMerchantDTO> request) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(ProcessConstants.ENTITY_ID, id)
        );
        return processStarter.startProcess(UpdateMerchantProcess.class, request, variables);
    }
}
