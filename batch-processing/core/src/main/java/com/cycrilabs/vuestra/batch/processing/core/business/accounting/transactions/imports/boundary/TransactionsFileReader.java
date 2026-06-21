package com.cycrilabs.vuestra.batch.processing.core.business.accounting.transactions.imports.boundary;

import java.io.File;
import java.io.Serializable;

import jakarta.batch.api.chunk.AbstractItemReader;
import jakarta.batch.runtime.context.JobContext;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.batch.processing.core.business.accounting.transactions.imports.control.BatchJobConfiguration;
import com.cycrilabs.vuestra.batch.processing.core.business.accounting.transactions.imports.control.TransactionsFileParser;
import com.cycrilabs.vuestra.batch.processing.core.business.accounting.transactions.imports.entity.BatchJobProperties;

import io.quarkus.logging.Log;

@Dependent
@Named
public class TransactionsFileReader extends AbstractItemReader {
    @Inject
    JobContext jobContext;
    @Inject
    BatchJobConfiguration config;

    private TransactionsFileParser parser;

    @Override
    public void open(final Serializable serializable) throws Exception {
        final String inputFile =
                jobContext.getProperties().getProperty(BatchJobProperties.INPUT_FILE);
        if (inputFile == null) {
            throw new IllegalArgumentException("Property 'inputFile' not specified.");
        }

        final File file = new File(config.getImportDirectory().resolve(inputFile).toString());
        if (!file.exists()) {
            final String message =
                    String.format("Input file '%s' not found.", file.getAbsoluteFile());
            throw new IllegalArgumentException(message);
        }

        Log.infof("Processing file '%s'.", file.getAbsoluteFile());
        parser = TransactionsFileParser.create(file);
    }

    @Override
    public void close() throws Exception {
        if (parser != null) {
            parser.close();
        }

        final String inputFile =
                jobContext.getProperties().getProperty(BatchJobProperties.INPUT_FILE);
        Log.infof("Finished file '%s'.", inputFile);
    }

    @Override
    public Object readItem() {
        while (parser.hasNext()) {
            final CreateTransactionDTO next = parser.next();
            if (next != null) {
                return next;
            }
        }
        return null;
    }
}
