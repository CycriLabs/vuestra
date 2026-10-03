package com.cycrilabs.vuestra.bpm.api.processes.control;

import java.util.HashMap;
import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestMetadataDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

@RequiredArgsConstructor
@RequestScoped
public class ProcessVariableCreator {
    private final ProcessVariableConverter processVariableConverter;
    private final AuthenticatedUser user;

    public static class ProcessVariableBuilder<T extends BpmnProcess<P, R>, P, R> {
        private final ProcessVariableConverter processVariableConverter;
        private final AuthenticatedUser user;
        private final Map<String, Object> variables;
        private T process;
        private ProcessRequestDTO<P> request;

        private ProcessVariableBuilder(
                final ProcessVariableConverter processVariableConverter,
                final AuthenticatedUser user
        ) {
            this.processVariableConverter = processVariableConverter;
            this.user = user;
            this.variables = new HashMap<>();
        }

        public ProcessVariableBuilder<T, P, R> withProcess(final T process) {
            this.process = process;
            return this;
        }

        public ProcessVariableBuilder<T, P, R> withRequest(final ProcessRequestDTO<P> request) {
            this.request = request;
            return this;
        }

        public ProcessVariableBuilder<T, P, R> withGeneralVariables() {
            if (user.getPersonId() != null) {
                variables.put(ProcessConstants.PROCESS_CREATOR, user.getPersonId());
            } else {
                variables.put(ProcessConstants.PROCESS_CREATOR, user.getPreferredUsername());
            }
            return this;
        }

        public ProcessVariableBuilder<T, P, R> withInputVariables(
                final Map<String, Object> inputVariables) {
            if (inputVariables != null) {
                this.variables.putAll(inputVariables);
            }
            return this;
        }

        public Map<String, Object> build() {
            if (process != null && request != null) {
                variables.putAll(process.addVariables(request));
            }

            if (request != null && request.getData() != null) {
                final Object payload = process.createProcessPayload(request);
                variables.put(ProcessConstants.PAYLOAD,
                        processVariableConverter.serialize(payload));
                final ProcessRequestMetadataDTO metadata = request.getMetadata();
                // TODO: get from metadata
                variables.put(ProcessConstants.VALIDATE_ONLY, Boolean.FALSE);
            }

            return variables;
        }
    }

    public <T extends BpmnProcess<P, R>, P, R> ProcessVariableBuilder<T, P, R> builder() {
        return new ProcessVariableBuilder<>(processVariableConverter, user);
    }
}
