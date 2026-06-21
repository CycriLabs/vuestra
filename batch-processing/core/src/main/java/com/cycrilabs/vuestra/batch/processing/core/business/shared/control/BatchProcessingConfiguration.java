package com.cycrilabs.vuestra.batch.processing.core.business.shared.control;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;

import lombok.Getter;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import com.cycrilabs.vuestra.batch.processing.core.EnvironmentConstants;

@Getter
@Dependent
public class BatchProcessingConfiguration {
    @Inject
    @ConfigProperty(name = EnvironmentConstants.BATCHES_INPUT_DIR)
    protected String batchDataDir;
}
