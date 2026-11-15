package com.cycrilabs.vuestra.batch.processing.core.executions.boundary;

import java.text.MessageFormat;
import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.executions.boundary.BatchExecutionsService;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterDTO;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.executions.control.BatchExecutionAssembler;
import com.cycrilabs.vuestra.batch.processing.core.executions.control.BatchJobLauncher;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobParameterValues;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobRegistry;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@ApplicationScoped
public class BatchExecutionsServiceImpl implements BatchExecutionsService {
    private static final String MANUAL_EXECUTIONS = "manual executions";

    private final BatchJobRegistry registry;
    private final BatchJobLauncher launcher;
    private final BatchExecutionAssembler assembler;
    private final AuthenticatedUser authenticatedUser;

    @Override
    public void validateStart(final String jobName, final StartBatchJobDTO request)
            throws DataNotFoundException {
        final BatchJobDefinition definition = findDefinition(jobName);
        resolveParameters(definition, request);
        launcher.checkNotRunning(definition);
    }

    @Override
    public BatchExecutionDTO start(final String jobName, final StartBatchJobDTO request)
            throws DataNotFoundException {
        final BatchJobDefinition definition = findDefinition(jobName);
        final Map<String, String> parameters = BatchJobParameterValues.toJobParameters(
                resolveParameters(definition, request));
        final long executionId = launcher.start(jobName, parameters,
                BatchJobLauncher.Origin.manual(authenticatedUser.getPreferredUsername()));
        return assembler.toDTO(executionId);
    }

    private BatchJobDefinition findDefinition(final String jobName)
            throws DataNotFoundException {
        return registry.findDefinition(jobName)
                .orElseThrow(() -> new DataNotFoundException(
                        MessageFormat.format("No batch job \"{0}\" found.", jobName)));
    }

    private static Map<String, Object> resolveParameters(final BatchJobDefinition definition,
            final StartBatchJobDTO request) {
        return BatchJobParameterValues.resolve(definition,
                request == null ? null : request.getParameters(),
                BatchJobParameterDTO::isManuallyChangeable, MANUAL_EXECUTIONS);
    }
}
