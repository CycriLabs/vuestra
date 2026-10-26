package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class SynchronizeEarningsProcess extends BpmnProcess<SyncEarningsDTO, EarningsSyncDTO> {
    public static final String BPMN_PROCESS_ID = "synchronize-earnings";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public EarningsSyncDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                EarningsSyncDTO.class);
    }
}
