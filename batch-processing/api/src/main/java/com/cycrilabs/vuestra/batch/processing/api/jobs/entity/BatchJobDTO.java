package com.cycrilabs.vuestra.batch.processing.api.jobs.entity;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;

/**
 * Job of the batch catalog.
 */
@Getter
@Setter
@NoArgsConstructor
public class BatchJobDTO {
    private String jobName;
    private String displayName;
    private String description;
    private boolean concurrentExecutionAllowed;
    private List<BatchJobParameterDTO> parameters = new ArrayList<>();
    /**
     * Newest execution of the job, {@code null} if it never ran.
     */
    private BatchExecutionDTO lastExecution;
}
