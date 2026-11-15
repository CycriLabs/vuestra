package com.cycrilabs.vuestra.accounting.api.exchangerates.entity;

import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Runs a synchronization of the exchange rates of a date range, both days included. Without
 * dates, the configured look-back window up to today is synchronized.
 */
@Getter
@Setter
@NoArgsConstructor
public class SyncExchangeRatesDTO {
    /**
     * First day to synchronize; defaults to the end date minus the configured look-back days.
     */
    private LocalDate startDate;
    /**
     * Last day to synchronize; defaults to today and must not be in the future.
     */
    private LocalDate endDate;
    /**
     * What started the run, shown with its result; {@code MANUAL} if not given, e.g.
     * {@code SCHEDULED} for a run started on a schedule.
     */
    private ExchangeRateSyncTrigger trigger;
}
