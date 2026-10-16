package com.cycrilabs.vuestra.accounting.api.exchangerates.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Status and result of a run of the exchange-rate synchronization. Every retrieved rate is
 * counted exactly once as created, updated, skipped or failed.
 */
@Getter
@Setter
@NoArgsConstructor
public class ExchangeRateSyncDTO {
    private ExchangeRateSyncStatus status;
    private ExchangeRateSyncTrigger trigger;
    /**
     * Id of the provider the rates were read from, e.g. {@code frankfurter}.
     */
    private String provider;
    /**
     * Currency of one unit of every synchronized rate ({@code fromCurrency}).
     */
    private String baseCurrency;
    /**
     * Currencies the rates were requested for ({@code toCurrency}).
     */
    private Set<String> currencies;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    /**
     * Number of rates the provider returned.
     */
    private int retrieved;
    /**
     * Number of rates that did not exist before.
     */
    private int created;
    /**
     * Number of synchronized rates whose value changed.
     */
    private int updated;
    /**
     * Number of rates that were unchanged or are maintained manually.
     */
    private int skipped;
    /**
     * Number of rates that were invalid or could not be saved.
     */
    private int failed;
    /**
     * Reasons of the failures; the number of messages is limited.
     */
    private List<String> errors = new ArrayList<>();
}
