package com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.control;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.persons.api.organizations.entity.CreateOrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;

@RequestScoped
public class CreateOrganizationProcess extends BpmnProcess<CreateOrganizationDTO, OrganizationDTO> {
    public static final String BPMN_PROCESS_ID = "create-organization";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public OrganizationDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                OrganizationDTO.class);
    }
}
