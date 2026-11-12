package com.cycrilabs.vuestra.orchestrator.web.business.query.batches.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.batches.boundary.BatchesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.batches.boundary.BatchesQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class BatchesQueryResourceImpl implements BatchesQueryResource {
    private final BatchesQueryService service;

    @Override
    public ListDTO<BatchJobDTO> readJobs() {
        return service.readJobs();
    }

    @Override
    public BatchJobDTO readJob(final String jobName) {
        try {
            return service.readJob(jobName);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
