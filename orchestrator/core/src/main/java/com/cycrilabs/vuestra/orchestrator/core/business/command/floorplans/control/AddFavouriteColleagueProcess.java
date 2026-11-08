package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FavouriteColleagueDTO;

@RequestScoped
public class AddFavouriteColleagueProcess extends BpmnProcess<Void, FavouriteColleagueDTO> {
    public static final String BPMN_PROCESS_ID = "add-favourite-colleague";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public FavouriteColleagueDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                FavouriteColleagueDTO.class);
    }
}
