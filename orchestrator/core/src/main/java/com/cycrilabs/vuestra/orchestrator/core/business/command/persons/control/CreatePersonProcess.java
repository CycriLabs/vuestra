package com.cycrilabs.vuestra.orchestrator.core.business.command.persons.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.persons.api.persons.entity.CreatePersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.utility.json.JsonUtil;

@RequestScoped
public class CreatePersonProcess extends BpmnProcess<CreatePersonDTO, PersonDTO> {
    public static final String BPMN_PROCESS_ID = "create-person";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public PersonDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return JsonUtil.fromJson(variables.get(ProcessConstants.PROCESS_RESULT).toString(),
                PersonDTO.class);
    }
}
