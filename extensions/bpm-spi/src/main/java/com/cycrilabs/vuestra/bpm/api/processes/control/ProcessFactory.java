package com.cycrilabs.vuestra.bpm.api.processes.control;

import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;

@RequestScoped
public class ProcessFactory {
    private final Instance<BpmnProcess<?, ?>> processInstances;

    @Inject
    public ProcessFactory(final Instance<BpmnProcess<?, ?>> processInstances) {
        this.processInstances = processInstances;
    }

    public <T extends BpmnProcess<?, ?>> T getInstance(final Class<T> processType) {
        return processInstances.select(processType).get();
    }
}
