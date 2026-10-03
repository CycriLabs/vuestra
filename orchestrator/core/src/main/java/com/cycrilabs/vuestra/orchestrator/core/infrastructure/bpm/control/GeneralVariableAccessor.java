package com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.control;

import java.util.Map;

import org.cibseven.bpm.engine.delegate.DelegateExecution;

import com.cycrilabs.vuestra.bpm.api.processes.control.ProcessVariableConverter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessErrorDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessEntity;

public class GeneralVariableAccessor {
    protected final ProcessVariableConverter processVariableConverter;
    protected final DelegateExecution execution;
    protected final Map<String, Object> variables;

    public GeneralVariableAccessor(final ProcessVariableConverter processVariableConverter,
            final DelegateExecution execution) {
        this.processVariableConverter = processVariableConverter;
        this.execution = execution;
        this.variables = execution.getVariables();
    }

    public <T> T getVariable(final String name, final Class<T> type) {
        final Object variable = variables.get(name);
        if (variable == null) {
            return null;
        }
        return processVariableConverter.deserialize(variable, type);
    }

    public void setVariable(final String name, final Object value) {
        if (value.getClass().isPrimitive()) {
            execution.setVariable(name, value);
        } else if (value instanceof String) {
            execution.setVariable(name, value);
        } else {
            execution.setVariable(name, processVariableConverter.serialize(value));
        }
    }

    public boolean isValidateOnly() {
        final Boolean validateOnly = getVariable(ProcessConstants.VALIDATE_ONLY, Boolean.class);
        return validateOnly != null && validateOnly.booleanValue();
    }

    public String getEntityId() {
        return getVariable(ProcessConstants.ENTITY_ID, String.class);
    }

    public String getBusinessKey() {
        return getVariable(ProcessConstants.BUSINESS_KEY, String.class);
    }

    public BusinessEntity getBusinessEntityType() {
        return BusinessEntity.valueOf(
                getVariable(ProcessConstants.BUSINESS_ENTITY_TYPE, String.class));
    }

    public String getCreator() {
        return getVariable(ProcessConstants.PROCESS_CREATOR, String.class);
    }

    public <T> T getPayload(final Class<T> type) {
        return getVariable(ProcessConstants.PAYLOAD, type);
    }

    public void setProcessResult(final Object result) {
        setVariable(ProcessConstants.PROCESS_RESULT, result);
    }

    public void setErrorPayload(final ProcessErrorDTO errorPayload) {
        setVariable(ProcessConstants.ERROR_PAYLOAD, errorPayload);
    }
}
