package com.cycrilabs.vuestra.batch.processing.api.executions.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Business object an execution failed to process.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BatchFailedItemDTO {
    private String reference;
    private String message;
}
