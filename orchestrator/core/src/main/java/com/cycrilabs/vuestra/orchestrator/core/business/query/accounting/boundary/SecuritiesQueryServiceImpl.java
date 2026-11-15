package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecuritiesService;
import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecurityPriceSyncService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityIconDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncStatus;
import com.cycrilabs.vuestra.accounting.api.marketdata.boundary.MarketDataService;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.SecurityPriceSync;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.SecuritiesQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountingSyncJobs;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class SecuritiesQueryServiceImpl implements SecuritiesQueryService {
    private final SecuritiesService service;
    private final MarketDataService marketData;
    private final SecurityPriceSyncService priceSync;
    private final AccountingSyncJobs syncJobs;

    @Override
    public ListDTO<SecurityDTO> read(final String search) {
        return service.read(search);
    }

    @Override
    public SecurityDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id);
    }

    @Override
    public SecurityIconDTO readIcon(final UUID id) throws DataNotFoundException {
        return service.readIcon(id);
    }

    @Override
    public ListDTO<SecurityPriceDTO> readPrices(final UUID id, final LocalDate startDate,
            final LocalDate endDate) throws DataNotFoundException {
        return service.readPrices(id, startDate, endDate);
    }

    @Override
    public SecurityFundamentalsDTO readFundamentals(final UUID id) throws DataNotFoundException {
        return marketData.readFundamentals(id);
    }

    /**
     * The run of accounting, or a run reported as running while its batch job is starting.
     */
    @Override
    public SecurityPriceSyncDTO readPriceSync() throws DataNotFoundException {
        final SecurityPriceSyncDTO last = AccountingSyncJobs.last(priceSync::read);
        return syncJobs.pending(SecurityPriceSync.JOB_NAME, last == null ? null : last.getStartedAt(),
                        last != null && last.getStatus() == SecurityPriceSyncStatus.RUNNING)
                .map(execution -> AccountingSyncJobs.pendingPriceSync(execution, last))
                .or(() -> Optional.ofNullable(last))
                .orElseThrow(() -> new DataNotFoundException(
                        "No security-price synchronization was started yet"));
    }
}
