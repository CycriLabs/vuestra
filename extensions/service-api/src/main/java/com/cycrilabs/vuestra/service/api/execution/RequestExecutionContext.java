package com.cycrilabs.vuestra.service.api.execution;

import jakarta.enterprise.context.RequestScoped;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@RequestScoped
public class RequestExecutionContext {
    /**
     * Flag to indicate if the request should be validated only. If true, the request will be
     * validated but no changes will be applied to the database.
     */
    private boolean validateOnly;

    /**
     * Validation mode to be used for the request. If not specified, the default validation mode
     * will be used.
     */
    private ValidationMode validation;
}
