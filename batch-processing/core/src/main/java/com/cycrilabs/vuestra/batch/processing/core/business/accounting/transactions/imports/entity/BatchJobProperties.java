package com.cycrilabs.vuestra.batch.processing.core.business.accounting.transactions.imports.entity;

import lombok.NoArgsConstructor;

/**
 * Constants for batch job properties related to the accounting transactions import job.
 */
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class BatchJobProperties {
    /**
     * The property name for the input file. The input is treated as a file or directory with
     * multiple files and each one is read by the job.
     */
    public static final String INPUT_FILE = "inputFile";
    /**
     * The property name for the account id. Transactions from the input file are added to this
     * account.
     */
    public static final String ACCOUNT_ID = "accountId";
}
