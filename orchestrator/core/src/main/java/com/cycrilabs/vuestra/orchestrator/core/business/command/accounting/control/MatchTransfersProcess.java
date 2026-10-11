package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.GenericType;

import com.cycrilabs.vuestra.accounting.api.transfers.entity.MatchTransfersDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.utility.json.JsonUtil;

@RequestScoped
public class MatchTransfersProcess extends BpmnProcess<MatchTransfersDTO, ListDTO<TransferDTO>> {
    public static final String BPMN_PROCESS_ID = "match-transfers";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public ListDTO<TransferDTO> createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return JsonUtil.fromJson(
                processVariableConverter.deserialize(
                        variables.get(ProcessConstants.PROCESS_RESULT), String.class),
                new GenericType<ListDTO<TransferDTO>>() {
                }.getType());
    }
}
