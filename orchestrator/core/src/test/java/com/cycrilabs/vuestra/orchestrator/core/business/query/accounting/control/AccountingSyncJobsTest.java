package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncStatus;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncStatus;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncTrigger;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;

class AccountingSyncJobsTest {
    private static final Instant CREATED = Instant.parse("2026-11-13T16:00:00Z");

    @Test
    void reportsAStartingPriceSyncAsRunningWithTheLastSuccess() {
        final SecurityPriceSyncDTO last = new SecurityPriceSyncDTO();
        last.setStatus(SecurityPriceSyncStatus.SUCCEEDED);
        last.setProvider("yfinance");
        last.setLastSuccessAt(LocalDateTime.of(2026, 11, 12, 22, 31));

        final SecurityPriceSyncDTO run = AccountingSyncJobs.pendingPriceSync(
                execution(BatchExecutionSource.SCHEDULED), last);

        assertThat(run.getStatus()).isEqualTo(SecurityPriceSyncStatus.RUNNING);
        assertThat(run.getTrigger()).isEqualTo(SecurityPriceSyncTrigger.SCHEDULED);
        assertThat(run.getStartedAt())
                .isEqualTo(LocalDateTime.ofInstant(CREATED, ZoneId.systemDefault()));
        assertThat(run.getProvider()).isEqualTo("yfinance");
        assertThat(run.getLastSuccessAt()).isEqualTo(last.getLastSuccessAt());
        assertThat(run.getFailures()).isEmpty();
    }

    @Test
    void takesTheRangeOfAStartingExchangeRateSyncFromTheRequest() {
        final SyncExchangeRatesDTO request = new SyncExchangeRatesDTO();
        request.setStartDate(LocalDate.of(2026, 10, 1));
        request.setEndDate(LocalDate.of(2026, 10, 31));

        final ExchangeRateSyncDTO run = AccountingSyncJobs.pendingExchangeRateSync(
                execution(BatchExecutionSource.MANUAL), null, request);

        assertThat(run.getStatus()).isEqualTo(ExchangeRateSyncStatus.RUNNING);
        assertThat(run.getTrigger()).isEqualTo(ExchangeRateSyncTrigger.MANUAL);
        assertThat(run.getStartDate()).isEqualTo(LocalDate.of(2026, 10, 1));
        assertThat(run.getEndDate()).isEqualTo(LocalDate.of(2026, 10, 31));
    }

    @Test
    void assumesTheWindowOfTheLastExchangeRateSyncWithoutDates() {
        final ExchangeRateSyncDTO last = new ExchangeRateSyncDTO();
        last.setStartDate(LocalDate.of(2026, 11, 3));
        last.setEndDate(LocalDate.of(2026, 11, 10));
        last.setBaseCurrency("EUR");
        last.setCurrencies(Set.of("USD"));

        final ExchangeRateSyncDTO run = AccountingSyncJobs.pendingExchangeRateSync(
                execution(BatchExecutionSource.SCHEDULED), last, null);

        assertThat(run.getEndDate()).isEqualTo(LocalDate.now());
        assertThat(run.getStartDate()).isEqualTo(LocalDate.now().minusDays(7));
        assertThat(run.getBaseCurrency()).isEqualTo("EUR");
        assertThat(run.getCurrencies()).containsExactly("USD");
    }

    private static BatchExecutionDTO execution(final BatchExecutionSource source) {
        final BatchExecutionDTO execution = new BatchExecutionDTO();
        execution.setExecutionId(7);
        execution.setSource(source);
        execution.setCreateTime(CREATED);
        return execution;
    }
}
