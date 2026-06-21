package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.accounting.api.merchants.entity.CreateMerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.MerchantDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class CreateMerchantProcess extends BpmnProcess<CreateMerchantDTO, MerchantDTO> {
    public static final String BPMN_PROCESS_ID = "create-transactions-merchant";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public MerchantDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                MerchantDTO.class);
    }
}
