package com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity;

import java.io.Serial;
import java.util.List;

import lombok.Getter;

import org.cibseven.bpm.engine.delegate.BpmnError;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * BPMN error signaling that the process input is invalid. It is thrown with the
 * {@link #ERROR_CODE} error code, so it can be caught by a corresponding error boundary event.
 */
@Getter
public class ProcessValidationError extends BpmnError {
    @Serial
    private static final long serialVersionUID = 1L;

    public static final String ERROR_CODE = "VALIDATION_ERROR";

    /**
     * Structured details on the validation failure, e.g. constraint violations.
     */
    private final List<APIErrorDetailDTO> details;

    public ProcessValidationError(final String message) {
        super(ERROR_CODE, message);
        this.details = List.of();
    }

    public ProcessValidationError(final List<APIErrorDetailDTO> details) {
        super(ERROR_CODE, "Validation failed.");
        this.details = List.copyOf(details);
    }
}
