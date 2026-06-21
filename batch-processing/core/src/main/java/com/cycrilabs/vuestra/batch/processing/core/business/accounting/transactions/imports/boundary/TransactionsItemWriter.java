package com.cycrilabs.vuestra.batch.processing.core.business.accounting.transactions.imports.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.batch.api.chunk.AbstractItemWriter;
import jakarta.batch.runtime.context.JobContext;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.batch.processing.core.business.accounting.transactions.imports.entity.BatchJobProperties;

import io.quarkus.logging.Log;

@Dependent
@Named
public class TransactionsItemWriter extends AbstractItemWriter {
    @Inject
    JobContext jobContext;
    @Inject
    TransactionsService transactionsService;

    @ActivateRequestContext
    @Override
    public void writeItems(final List<Object> items) {
        final UUID accountId = UUID.fromString(
                jobContext.getProperties().getProperty(BatchJobProperties.ACCOUNT_ID));
        Log.infof("Writing item chunk of size %d.", Integer.valueOf(items.size()));
        transactionsService.createBulk(accountId, items.stream()
                .map(CreateTransactionDTO.class::cast)
                .toList());
    }
}
