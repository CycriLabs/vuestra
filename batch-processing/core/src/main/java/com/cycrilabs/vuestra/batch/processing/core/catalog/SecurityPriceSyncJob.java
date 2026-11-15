package com.cycrilabs.vuestra.batch.processing.core.catalog;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecurityPriceSyncService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncFailureDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncStatus;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SyncSecurityPricesDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.SecurityPriceSync;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJob;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobContext;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyType;

import io.quarkus.logging.Log;

/**
 * Synchronizes the prices of the watched securities, or of the given ones, through the
 * synchronization of accounting. Scheduled executions do nothing while market data is disabled.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class SecurityPriceSyncJob implements BatchJob {
    /**
     * Working days at 22:30, after the close of the European and the US exchanges.
     */
    static final String DEFAULT_CRON = "0 30 22 ? * MON-FRI";
    private static final String UUID_PATTERN =
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}";
    private static final String UUIDS_PATTERN =
            UUID_PATTERN + "(\\s*,\\s*" + UUID_PATTERN + ")*";
    /**
     * Room for a few hundred ids; texts are limited to 255 characters by default.
     */
    private static final int MAX_SECURITY_IDS_LENGTH = 10_000;

    private final SecurityPriceSyncService service;
    private final CatalogJobSchedules schedules;

    @Override
    public BatchJobDefinition definition() {
        return BatchJobDefinition.builder()
                .jobName(SecurityPriceSync.JOB_NAME)
                .displayName("Security-price synchronization")
                .description("Reads the quotes of the watched securities from the configured "
                        + "market-data provider and stores them as prices.")
                .parameter(BatchJobParameterDTO.builder()
                        .key(SecurityPriceSync.SECURITY_IDS)
                        .name("Securities")
                        .description("Comma-separated ids of the securities to synchronize; by "
                                + "default all watched securities.")
                        .type(PropertyType.TEXT)
                        .pattern(UUIDS_PATTERN)
                        .maxLength(Integer.valueOf(MAX_SECURITY_IDS_LENGTH))
                        .build())
                .defaultSchedule(schedules.defaultSchedule(SecurityPriceSync.JOB_NAME,
                        DEFAULT_CRON, "Europe/Berlin"))
                .build();
    }

    @Override
    public void execute(final BatchJobContext context) {
        final boolean scheduled = context.source() == BatchExecutionSource.SCHEDULED;
        final SyncSecurityPricesDTO payload = new SyncSecurityPricesDTO();
        payload.setTrigger(scheduled
                           ? SecurityPriceSyncTrigger.SCHEDULED
                           : SecurityPriceSyncTrigger.MANUAL);
        payload.setSecurityIds(context.parameters()
                .getString(SecurityPriceSync.SECURITY_IDS)
                .map(SecurityPriceSyncJob::securityIds)
                .orElse(null));
        final SecurityPriceSyncDTO result;
        try {
            result = service.synchronize(payload);
        } catch (final MarketDataUnavailableException e) {
            if (scheduled) {
                Log.debug("Market data is disabled, the security prices are not synchronized");
                return;
            }
            throw e;
        }
        context.addFetched(result.getSecurities());
        context.addProcessed(result.getSucceeded());
        for (final SecurityPriceSyncFailureDTO failure : result.getFailures()) {
            context.addFailed("security " + failure.getTicker(), failure.getMessage());
        }
        // the result keeps only the first failures
        context.addFailed(Math.max(0, result.getFailed() - result.getFailures().size()));
        if (result.getStatus() == SecurityPriceSyncStatus.FAILED) {
            throw new IllegalStateException("The security-price synchronization failed"
                    + (result.getError() == null ? "" : ": " + result.getError()));
        }
    }

    private static Set<UUID> securityIds(final String ids) {
        return Arrays.stream(ids.split(","))
                .map(String::strip)
                .map(UUID::fromString)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
