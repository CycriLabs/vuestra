package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRateSyncService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRatesService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncStatus;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRatesFilterDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.ExchangeRateSync;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.ExchangeRatesQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountingSyncJobs;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ExchangeRatesQueryServiceImpl implements ExchangeRatesQueryService {
    private final ExchangeRatesService service;
    private final ExchangeRateSyncService syncService;
    private final AccountingSyncJobs syncJobs;

    @Override
    public ListDTO<ExchangeRateDTO> read(final ExchangeRatesFilterDTO filter) {
        return service.read(filter);
    }

    @Override
    public ExchangeRateDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id);
    }

    /**
     * The run of accounting, or a run reported as running while its batch job is starting.
     */
    @Override
    public ExchangeRateSyncDTO readSync() throws DataNotFoundException {
        final ExchangeRateSyncDTO last = AccountingSyncJobs.last(syncService::read);
        return syncJobs.pending(ExchangeRateSync.JOB_NAME, last == null ? null : last.getStartedAt(),
                        last != null && last.getStatus() == ExchangeRateSyncStatus.RUNNING)
                .map(execution -> AccountingSyncJobs.pendingExchangeRateSync(execution, last, null))
                .or(() -> Optional.ofNullable(last))
                .orElseThrow(() -> new DataNotFoundException(
                        "No exchange-rate synchronization was started yet"));
    }
}
