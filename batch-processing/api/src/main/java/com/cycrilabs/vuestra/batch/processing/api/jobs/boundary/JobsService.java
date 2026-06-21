package com.cycrilabs.vuestra.batch.processing.api.jobs.boundary;

import java.util.Properties;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.JobExecutionDTO;

public interface JobsService {
    JobExecutionDTO start(final String jobXmlName, final Properties jobParamsAsProps);
}
