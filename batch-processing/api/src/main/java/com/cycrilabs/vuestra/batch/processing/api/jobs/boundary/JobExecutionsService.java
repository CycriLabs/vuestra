package com.cycrilabs.vuestra.batch.processing.api.jobs.boundary;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.JobExecutionDTO;

public interface JobExecutionsService {
    JobExecutionDTO getJobExecution(final long jobExecutionId);
}
