package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;

@RequestScoped
public class CreateFloorPlanClosureProcess extends BpmnProcess<CreateFloorPlanClosureDTO, FloorPlanClosureDTO> {
    public static final String BPMN_PROCESS_ID = "create-floor-plan-closure";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public FloorPlanClosureDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                FloorPlanClosureDTO.class);
    }
}
