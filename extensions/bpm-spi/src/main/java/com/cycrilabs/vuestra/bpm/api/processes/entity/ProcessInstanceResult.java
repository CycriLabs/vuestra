package com.cycrilabs.vuestra.bpm.api.processes.entity;

import java.util.Map;

import lombok.Getter;

import com.cycrilabs.vuestra.bpm.api.processes.control.JsonMapper;

@Getter
public class ProcessInstanceResult {
    private final JsonMapper jsonMapper;
    private final String processDefinitionKey;
    private final String bpmnProcessId;
    private final String version;
    private final String processInstanceKey;
    private final String tenantId;
    private final String variables;
    private Map<String, Object> variablesAsMap;

    public ProcessInstanceResult(
            final JsonMapper jsonMapper,
            final String processDefinitionKey,
            final String bpmnProcessId,
            final String version,
            final String processInstanceKey,
            final String variables,
            final String tenantId
    ) {
        this.jsonMapper = jsonMapper;
        this.processDefinitionKey = processDefinitionKey;
        this.bpmnProcessId = bpmnProcessId;
        this.version = version;
        this.processInstanceKey = processInstanceKey;
        this.variables = variables;
        this.tenantId = tenantId;
    }

    public Map<String, Object> getVariablesAsMap() {
        if (variablesAsMap == null) {
            variablesAsMap = jsonMapper.fromJsonAsMap(variables);
        }
        return variablesAsMap;
    }

    public <T> T getVariablesAsType(final Class<T> variableType) {
        return jsonMapper.fromJson(this.variables, variableType);
    }

    public Object getVariable(final String name) {
        final Map<String, Object> variables = this.getVariablesAsMap();
        if (!variables.containsKey(name)) {
            throw new ClientException(String.format("The variable %s is not available", name));
        } else {
            return this.getVariablesAsMap().get(name);
        }
    }
}
