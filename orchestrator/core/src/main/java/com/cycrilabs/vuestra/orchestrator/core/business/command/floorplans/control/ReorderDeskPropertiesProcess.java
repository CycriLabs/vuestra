package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control;

import java.util.List;
import java.util.Map;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.GenericType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionOrderDTO;
import com.cycrilabs.vuestra.utility.json.JsonUtil;

@RequestScoped
public class ReorderDeskPropertiesProcess
        extends BpmnProcess<PropertyDefinitionOrderDTO, List<PropertyDefinitionDTO>> {
    public static final String BPMN_PROCESS_ID = "reorder-desk-properties";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public List<PropertyDefinitionDTO> createResponseData(
            final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return JsonUtil.fromJson(
                processVariableConverter.deserialize(
                        variables.get(ProcessConstants.PROCESS_RESULT), String.class),
                new GenericType<List<PropertyDefinitionDTO>>() {
                }.getType());
    }
}
