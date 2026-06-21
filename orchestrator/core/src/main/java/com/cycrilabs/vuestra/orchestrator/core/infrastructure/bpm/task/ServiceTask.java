package com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task;

import java.util.Map;

import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;

import org.cibseven.bpm.engine.delegate.DelegateExecution;
import org.cibseven.bpm.engine.delegate.JavaDelegate;

import com.cycrilabs.vuestra.bpm.api.processes.control.ProcessVariableConverter;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.control.GeneralVariableAccessor;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.validation.control.BeanValidationService;

public abstract class ServiceTask implements JavaDelegate {
    @Inject
    protected BeanValidationService beanValidationService;
    @Inject
    protected ProcessVariableConverter processVariableConverter;

    protected GeneralVariableAccessor generalVariableAccessor;
    protected Map<String, Object> variables;

    @Override
    @ActivateRequestContext
    public void execute(final DelegateExecution execution) throws Exception {
        generalVariableAccessor = new GeneralVariableAccessor(processVariableConverter, execution);
        variables = execution.getVariables();

        execute();
    }

    protected abstract void execute() throws Exception;

    protected <T> T getVariable(final String name, final Class<T> type) {
        return generalVariableAccessor.getVariable(name, type);
    }

    protected void setVariable(final String name, final Object value) {
        generalVariableAccessor.setVariable(name, value);
    }
}
