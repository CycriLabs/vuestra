package com.cycrilabs.vuestra.batch.processing.core.jobs.boundary;

import java.text.MessageFormat;
import java.util.List;
import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.jobs.boundary.BatchJobsService;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.executions.boundary.BatchExecutionsRepository;
import com.cycrilabs.vuestra.batch.processing.core.executions.boundary.BatchExecutionsRepository.ExecutionRow;
import com.cycrilabs.vuestra.batch.processing.core.executions.control.BatchExecutionAssembler;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobMapper;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobRegistry;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@ApplicationScoped
public class BatchJobsServiceImpl implements BatchJobsService {
    private final BatchJobRegistry registry;
    private final BatchJobMapper mapper;
    private final BatchExecutionsRepository executionsRepository;
    private final BatchExecutionAssembler executionAssembler;

    @Override
    public List<BatchJobDTO> read() {
        final Map<String, ExecutionRow> lastExecutions =
                executionsRepository.findLastExecutionPerJob();
        return registry.definitions()
                .stream()
                .map(definition -> toDTO(definition, lastExecutions))
                .toList();
    }

    @Override
    public BatchJobDTO read(final String jobName) throws DataNotFoundException {
        return registry.findDefinition(jobName)
                .map(definition -> toDTO(definition,
                        executionsRepository.findLastExecutionPerJob()))
                .orElseThrow(() -> new DataNotFoundException(
                        MessageFormat.format("No batch job \"{0}\" found.", jobName)));
    }

    private BatchJobDTO toDTO(final BatchJobDefinition definition,
            final Map<String, ExecutionRow> lastExecutions) {
        final BatchJobDTO dto = mapper.toDTO(definition);
        final ExecutionRow last = lastExecutions.get(definition.getJobName());
        if (last != null) {
            dto.setLastExecution(executionAssembler.toDTO(last));
        }
        return dto;
    }
}
