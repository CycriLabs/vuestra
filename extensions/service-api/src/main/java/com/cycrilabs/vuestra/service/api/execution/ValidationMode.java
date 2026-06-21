package com.cycrilabs.vuestra.service.api.execution;

import java.util.Arrays;

public enum ValidationMode {
    /**
     * Default validation mode, which performs validation as defined by the REST endpoint, i.e.
     * it will validate the request body and query parameters as per the JAX-RS annotations and
     * perform any additional validation specified in the endpoint implementation.
     */
    DEFAULT,
    /**
     * This mode performs validation but does not execute the request. This is useful for
     * scenarios where you want to check if the request is valid without actually processing it.
     * It can be used for pre-flight checks or to ensure that the request meets certain criteria
     * before proceeding with the actual execution.
     */
    VALIDATION_ONLY,
    /**
     * This mode skips all validation, allowing the request to proceed without any checks.
     * Use this mode with caution, as it may lead to unexpected behavior if the request does not
     * conform to the expected format or constraints.
     */
    SKIP_VALIDATION;

    public static ValidationMode fromString(final String validationMode) {
        if (validationMode == null || validationMode.isBlank()) {
            return DEFAULT;
        }

        return Arrays.stream(ValidationMode.values()).
                filter(mode -> mode.name().equalsIgnoreCase(validationMode))
                .findFirst()
                .orElse(DEFAULT);
    }
}
