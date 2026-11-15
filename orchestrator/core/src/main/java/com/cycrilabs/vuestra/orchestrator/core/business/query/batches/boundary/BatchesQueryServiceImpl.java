package com.cycrilabs.vuestra.orchestrator.core.business.query.batches.boundary;

import java.util.List;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.jobs.boundary.BatchJobsService;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.batches.boundary.BatchesQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class BatchesQueryServiceImpl implements BatchesQueryService {
    private final BatchJobsService jobsService;

    @Override
    public ListDTO<BatchJobDTO> readJobs() {
        final List<BatchJobDTO> jobs = jobsService.read();
        return new ListDTO<>(jobs, Long.valueOf(jobs.size()));
    }

    @Override
    public BatchJobDTO readJob(final String jobName) throws DataNotFoundException {
        return jobsService.read(jobName);
    }
}
