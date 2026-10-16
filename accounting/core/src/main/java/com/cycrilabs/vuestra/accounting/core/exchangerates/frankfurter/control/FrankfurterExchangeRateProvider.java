package com.cycrilabs.vuestra.accounting.core.exchangerates.frankfurter.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateProvider;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateProviderException;
import com.cycrilabs.vuestra.accounting.core.exchangerates.frankfurter.entity.FrankfurterTimeSeries;

import io.quarkus.logging.Log;

/**
 * Exchange rates of a Frankfurter server: the reference rates of the European Central Bank, one
 * rate per working day, available without an API key.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class FrankfurterExchangeRateProvider implements ExchangeRateProvider {
    public static final String ID = "frankfurter";

    private final FrankfurterGateway gateway;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public List<SetExchangeRateDTO> rates(final String baseCurrency, final Set<String> currencies,
            final LocalDate startDate, final LocalDate endDate) {
        final List<SetExchangeRateDTO> rates = gateway.timeSeries(baseCurrency, currencies,
                        startDate, endDate)
                .map(series -> toRates(series, baseCurrency, startDate, endDate))
                .orElseGet(List::of);
        final Set<String> missing = new TreeSet<>(currencies);
        rates.forEach(rate -> missing.remove(rate.getToCurrency()));
        if (!missing.isEmpty()) {
            Log.warnf("Frankfurter has no rates of %s to %s from %s to %s", baseCurrency, missing,
                    startDate, endDate);
        }
        return rates;
    }

    /**
     * Maps the time series to rates of the base currency, sorted by date and currency. Frankfurter
     * also returns the last rate before the start date, which is left out.
     *
     * @throws ExchangeRateProviderException if the series is not one of the base currency per
     *         unit or has an invalid date
     */
    static List<SetExchangeRateDTO> toRates(final FrankfurterTimeSeries series,
            final String baseCurrency, final LocalDate startDate, final LocalDate endDate) {
        if (!baseCurrency.equals(series.getBase())) {
            throw invalid("rates of " + series.getBase() + " instead of " + baseCurrency);
        }
        if (series.getAmount() != null && series.getAmount().compareTo(BigDecimal.ONE) != 0) {
            throw invalid("rates for an amount of " + series.getAmount() + " instead of 1");
        }
        final List<SetExchangeRateDTO> rates = new ArrayList<>();
        for (final Map.Entry<String, Map<String, BigDecimal>> day : series.getRates()
                .entrySet()) {
            final LocalDate date = parse(day.getKey());
            if (date.isBefore(startDate) || date.isAfter(endDate)) {
                continue;
            }
            day.getValue().forEach((currency, rate) -> rates.add(rate(baseCurrency, currency,
                    date, rate)));
        }
        rates.sort(Comparator.comparing(SetExchangeRateDTO::getDate)
                .thenComparing(SetExchangeRateDTO::getToCurrency));
        return rates;
    }

    private static SetExchangeRateDTO rate(final String baseCurrency, final String currency,
            final LocalDate date, final BigDecimal value) {
        final SetExchangeRateDTO rate = new SetExchangeRateDTO();
        rate.setFromCurrency(baseCurrency);
        rate.setToCurrency(currency);
        rate.setDate(date);
        rate.setRate(value);
        return rate;
    }

    private static LocalDate parse(final String date) {
        try {
            return LocalDate.parse(date);
        } catch (final DateTimeParseException e) {
            throw new ExchangeRateProviderException("Frankfurter returned the invalid date "
                    + date, e);
        }
    }

    private static ExchangeRateProviderException invalid(final String reason) {
        return new ExchangeRateProviderException("Frankfurter returned " + reason, null);
    }
}
