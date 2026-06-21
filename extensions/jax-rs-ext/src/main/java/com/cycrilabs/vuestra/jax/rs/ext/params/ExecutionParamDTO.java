package com.cycrilabs.vuestra.jax.rs.ext.params;

import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.execution.ValidationMode;

/**
 * Generic execution parameters for any endpoint.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class ExecutionParamDTO {
    public static final String VALIDATE_ONLY = "validateOnly";
    public static final String VALIDATION = "validation";

    /**
     * Flag to indicate if the request should be validated only. If true, the request will be
     * validated but no changes will be applied to the database.
     */
    @QueryParam(VALIDATE_ONLY)
    private boolean validateOnly;

    /**
     * Validation mode to be used for the request. If not specified, the default validation mode
     * will be used.
     */
    @QueryParam(VALIDATION)
    @DefaultValue("default")
    private ValidationMode validation = ValidationMode.DEFAULT;
}
