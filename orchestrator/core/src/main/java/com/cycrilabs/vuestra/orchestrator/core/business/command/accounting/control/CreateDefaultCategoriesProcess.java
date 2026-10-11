package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.GenericType;

import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.utility.json.JsonUtil;

@RequestScoped
public class CreateDefaultCategoriesProcess
        extends BpmnProcess<EmptyDataDTO, ListDTO<CategoryDTO>> {
    public static final String BPMN_PROCESS_ID = "create-default-transaction-categories";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public ListDTO<CategoryDTO> createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return JsonUtil.fromJson(
                processVariableConverter.deserialize(
                        variables.get(ProcessConstants.PROCESS_RESULT), String.class),
                new GenericType<ListDTO<CategoryDTO>>() {
                }.getType());
    }
}
