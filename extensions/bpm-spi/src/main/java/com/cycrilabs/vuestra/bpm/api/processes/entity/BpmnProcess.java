package com.cycrilabs.vuestra.bpm.api.processes.entity;

import java.util.Collections;
import java.util.Map;

import jakarta.inject.Inject;

import com.cycrilabs.vuestra.bpm.api.processes.control.ProcessVariableConverter;

public abstract class BpmnProcess<T, R> {
    @Inject
    protected ProcessVariableConverter processVariableConverter;

    public abstract String getProcessId();

    /**
     * The main process payload which is stored under the {@link ProcessConstants#PAYLOAD} variable
     * in the process instance.
     * This is typically the whole request data from the {@link ProcessRequestDTO} but can be a
     * subset of it.
     */
    public Object createProcessPayload(final ProcessRequestDTO<T> request) {
        return request.getData();
    }

    public Map<String, Object> addVariables(final ProcessRequestDTO<T> request) {
        return Collections.emptyMap();
    }

    public abstract R createResponseData(final ProcessInstanceResult processResult);
}
