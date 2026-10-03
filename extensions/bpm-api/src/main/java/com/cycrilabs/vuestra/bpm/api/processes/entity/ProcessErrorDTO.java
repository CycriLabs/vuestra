package com.cycrilabs.vuestra.bpm.api.processes.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Error raised within a process execution, e.g. a BPMN error caught by an error boundary event. It
 * is stored under the {@link ProcessConstants#ERROR_PAYLOAD} variable in the process instance.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProcessErrorDTO {
    /**
     * The BPMN error code, e.g. {@code VALIDATION_ERROR}.
     */
    private String code;
    /**
     * General error message.
     */
    private String message;
    /**
     * Additional structured details on the error, e.g. constraint violations.
     */
    private Object details;
}
