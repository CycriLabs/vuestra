package com.cycrilabs.vuestra.accounting.core.exchangerates.frankfurter.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateProvider;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateProviderException;
import com.cycrilabs.vuestra.accounting.core.exchangerates.frankfurter.entity.FrankfurterTimeSeries;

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
    public Rates rates(final String baseCurrency, final Set<String> currencies,
            final LocalDate startDate, final LocalDate endDate) {
        return gateway.timeSeries(baseCurrency, currencies, startDate, endDate)
                .map(series -> toRates(series, baseCurrency, startDate, endDate))
                .orElseGet(() -> new Rates(List.of(), null));
    }

    /**
     * Maps the time series to rates of the base currency, sorted by date and currency. Frankfurter
     * also returns the last rate before the start date, which is left out of the rates but
     * reported as the latest date if the range has no published rates, e.g. only holidays.
     *
     * @throws ExchangeRateProviderException if the series is not one of the base currency per
     *         unit or has an invalid date
     */
    static Rates toRates(final FrankfurterTimeSeries series,
            final String baseCurrency, final LocalDate startDate, final LocalDate endDate) {
        if (!baseCurrency.equals(series.getBase())) {
            throw invalid("rates of " + series.getBase() + " instead of " + baseCurrency);
        }
        if (series.getAmount() != null && series.getAmount().compareTo(BigDecimal.ONE) != 0) {
            throw invalid("rates for an amount of " + series.getAmount() + " instead of 1");
        }
        final List<SetExchangeRateDTO> rates = new ArrayList<>();
        LocalDate latestDate = null;
        for (final Map.Entry<String, Map<String, BigDecimal>> day : series.getRates()
                .entrySet()) {
            final LocalDate date = parse(day.getKey());
            if (!date.isAfter(endDate) && (latestDate == null || date.isAfter(latestDate))) {
                latestDate = date;
            }
            if (date.isBefore(startDate) || date.isAfter(endDate)) {
                continue;
            }
            day.getValue().forEach((currency, rate) -> rates.add(rate(baseCurrency, currency,
                    date, rate)));
        }
        rates.sort(Comparator.comparing(SetExchangeRateDTO::getDate)
                .thenComparing(SetExchangeRateDTO::getToCurrency));
        return new Rates(rates, latestDate);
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
