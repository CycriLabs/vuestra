package com.cycrilabs.vuestra.batch.processing.core.api.jobs.control;

import java.util.Properties;

import jakarta.batch.operations.JobOperator;
import jakarta.batch.operations.JobSecurityException;
import jakarta.batch.operations.JobStartException;
import jakarta.batch.operations.NoSuchJobExecutionException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.jobs.boundary.JobsService;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.JobExecutionDTO;

@RequiredArgsConstructor
@ApplicationScoped
public class JobsServiceImpl implements JobsService {
    private final JobOperator jobOperator;
    private final JobExecutionMapper mapper;

    @Override
    public JobExecutionDTO start(final String jobXmlName, final Properties jobParameters)
            throws JobStartException, JobSecurityException, NoSuchJobExecutionException {
        // TODO: add a validation specific to the job and the provided parameters
        final long jobExecutionId = jobOperator.start(jobXmlName, jobParameters);

        final long jobInstanceId = jobOperator.getJobInstance(jobExecutionId).getInstanceId();
        final JobExecutionDTO dto = mapper.toDTO(jobOperator.getJobExecution(jobExecutionId));
        dto.setJobInstanceId(jobInstanceId);
        return dto;
    }
}
