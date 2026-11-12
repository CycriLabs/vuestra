package com.cycrilabs.vuestra.batch.processing.api.executions.entity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Execution with its parameters, steps, failure and statistics.
 */
@Getter
@Setter
@NoArgsConstructor
public class BatchExecutionDetailsDTO extends BatchExecutionDTO {
    private Map<String, String> parameters = new LinkedHashMap<>();
    /**
     * Exception of the first failed step, as stored by the batch runtime.
     */
    private String failure;
    private List<BatchStepExecutionDTO> steps = new ArrayList<>();
    /**
     * {@code null} if the job recorded no statistics.
     */
    private BatchExecutionStatisticsDTO statistics;
    private boolean stoppable;
    /**
     * Whether the execution failed or was stopped and is the newest execution of its job
     * instance.
     */
    private boolean restartable;
    /**
     * Execution this one restarted.
     */
    private Long restartedExecutionId;
}
