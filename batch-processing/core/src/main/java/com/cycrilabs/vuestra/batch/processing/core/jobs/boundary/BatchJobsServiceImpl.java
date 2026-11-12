package com.cycrilabs.vuestra.batch.processing.core.jobs.boundary;

import java.text.MessageFormat;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.jobs.boundary.BatchJobsService;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobMapper;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobRegistry;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@ApplicationScoped
public class BatchJobsServiceImpl implements BatchJobsService {
    private final BatchJobRegistry registry;
    private final BatchJobMapper mapper;

    @Override
    public List<BatchJobDTO> read() {
        return registry.definitions().stream().map(mapper::toDTO).toList();
    }

    @Override
    public BatchJobDTO read(final String jobName) throws DataNotFoundException {
        return registry.findDefinition(jobName)
                .map(mapper::toDTO)
                .orElseThrow(() -> new DataNotFoundException(
                        MessageFormat.format("No batch job \"{0}\" found.", jobName)));
    }
}
