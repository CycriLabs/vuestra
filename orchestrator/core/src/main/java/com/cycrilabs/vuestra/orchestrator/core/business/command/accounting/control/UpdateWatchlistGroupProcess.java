package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistGroupDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;

@RequestScoped
public class UpdateWatchlistGroupProcess
        extends BpmnProcess<UpdateWatchlistGroupDTO, WatchlistGroupDTO> {
    public static final String BPMN_PROCESS_ID = "update-watchlist-group";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public WatchlistGroupDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                WatchlistGroupDTO.class);
    }
}
