package com.cycrilabs.vuestra.batch.processing.core.business.accounting.transactions.imports.control;

import java.nio.file.Path;
import java.nio.file.Paths;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;

import lombok.Getter;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import com.cycrilabs.vuestra.batch.processing.core.EnvironmentConstants;
import com.cycrilabs.vuestra.batch.processing.core.business.shared.control.BatchProcessingConfiguration;

@Dependent
public class BatchJobConfiguration {
    @Inject
    BatchProcessingConfiguration configuration;
    @Inject
    @ConfigProperty(name = EnvironmentConstants.ACCOUNTING_TRANSACTIONS_IMPORT_DIR,
            defaultValue = "account-transactions-import")
    String inputDirectory;

    /**
     * The absolute path to the import directory.
     */
    @Getter
    private Path importDirectory;

    @PostConstruct
    public void init() {
        importDirectory = Paths.get(configuration.getBatchDataDir())
                .resolve(inputDirectory);
    }
}
