package com.cycrilabs.vuestra.batch.processing.core;

import lombok.NoArgsConstructor;

/**
 * Constants for environment variables related to the batch-processing module.
 */
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class EnvironmentConstants {
    /**
     * The environment variable name for the directory where all files for file batch processing is
     * stored.
     */
    public static final String BATCHES_INPUT_DIR = "BATCHES_INPUT_DIR";

    /**
     * The environment variable name for the directory where all files accounting transactions are
     * stored.
     */
    public static final String ACCOUNTING_TRANSACTIONS_IMPORT_DIR =
            "ACCOUNTING_TRANSACTIONS_IMPORT_JOB_DIRECTORY";
}
