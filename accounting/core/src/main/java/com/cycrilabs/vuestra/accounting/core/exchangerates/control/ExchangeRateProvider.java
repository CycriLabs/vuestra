package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;

/**
 * Source of exchange rates, e.g. a Frankfurter server with the reference rates of the ECB.
 * Implementations are CDI beans and are selected by their {@link #id()} with
 * {@code vuestra.accounting.exchange-rates.sync.provider}.
 */
public interface ExchangeRateProvider {
    String id();

    /**
     * Reads the rates {@code 1 baseCurrency = rate currency} of the given currencies for every day
     * of the range the provider has a rate for, both days included. Currencies the provider does
     * not know are left out.
     *
     * @throws ExchangeRateProviderException if the provider cannot be reached or its response is
     *         invalid
     */
    Rates rates(String baseCurrency, Set<String> currencies, LocalDate startDate,
            LocalDate endDate);

    /**
     * Rates of a range.
     *
     * @param rates the rates within the range
     * @param latestDate the latest day up to the end of the range the provider has published
     *         rates for, also before the range, e.g. if the range has only holidays or only today
     *         before the publication; {@code null} if the provider did not report it, e.g.
     *         because it does not know the currencies. The synchronization fails if it is too
     *         old, see {@code vuestra.accounting.exchange-rates.sync.max-publication-gap-weekdays}.
     */
    record Rates(List<SetExchangeRateDTO> rates, LocalDate latestDate) {
    }
}
