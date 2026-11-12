package com.cycrilabs.vuestra.batch.processing.api.executions.entity;

import java.util.HashMap;
import java.util.Map;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Manual start of a batch job.
 */
@Getter
@Setter
@NoArgsConstructor
public class StartBatchJobDTO {
    /**
     * Values of the parameters that can be changed for manual executions, by parameter name;
     * missing or blank values get the default of the parameter.
     */
    @NotNull
    private Map<String, String> parameters = new HashMap<>();
}
