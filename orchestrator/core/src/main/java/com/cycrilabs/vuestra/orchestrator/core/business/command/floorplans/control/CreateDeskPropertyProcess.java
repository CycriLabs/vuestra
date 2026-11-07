package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.SavePropertyDefinitionDTO;

@RequestScoped
public class CreateDeskPropertyProcess
        extends BpmnProcess<SavePropertyDefinitionDTO, PropertyDefinitionDTO> {
    public static final String BPMN_PROCESS_ID = "create-desk-property";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public PropertyDefinitionDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                PropertyDefinitionDTO.class);
    }
}
