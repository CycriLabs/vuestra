package com.cycrilabs.vuestra.batch.processing.api.jobs.boundary;

import java.util.List;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Reads the catalog of batch jobs.
 */
public interface BatchJobsService {
    /**
     * Reads all jobs, sorted by display name.
     */
    List<BatchJobDTO> read();

    /**
     * Reads the job with the given name.
     *
     * @throws DataNotFoundException if no job with that name is registered
     */
    BatchJobDTO read(String jobName) throws DataNotFoundException;
}
