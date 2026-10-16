package com.cycrilabs.vuestra.accounting.core.exchangerates.frankfurter.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import jakarta.json.bind.JsonbBuilder;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateProvider.Rates;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateProviderException;
import com.cycrilabs.vuestra.accounting.core.exchangerates.frankfurter.entity.FrankfurterTimeSeries;

class FrankfurterExchangeRateProviderTest {
    private static final LocalDate START = LocalDate.of(2026, 10, 12);
    private static final LocalDate END = LocalDate.of(2026, 10, 14);
    /**
     * Answer of {@code /v1/2026-10-12..2026-10-14?base=EUR&symbols=CHF,USD}; Frankfurter also
     * returns the last rate before the start date.
     */
    private static final String SERIES = """
            {"amount":1.0,"base":"EUR","start_date":"2026-10-09","end_date":"2026-10-14",
             "rates":{"2026-10-09":{"CHF":0.9301,"USD":1.1174},
                      "2026-10-12":{"CHF":0.9312,"USD":1.1181},
                      "2026-10-14":{"CHF":0.933,"USD":1.1195}}}""";

    private final FakeGateway gateway = new FakeGateway();
    private final FrankfurterExchangeRateProvider provider =
            new FrankfurterExchangeRateProvider(gateway);

    private static FrankfurterTimeSeries series(final String json) {
        return JsonbBuilder.create().fromJson(json, FrankfurterTimeSeries.class);
    }

    @Test
    void mapsTheTimeSeriesToRatesOfTheBaseCurrencyWithinTheRange() {
        gateway.series = Optional.of(series(SERIES));

        final Rates rates = provider.rates("EUR", Set.of("CHF", "USD"), START, END);

        assertThat(rates.latestDate()).isEqualTo(END);
        assertThat(rates.rates()).extracting(SetExchangeRateDTO::getFromCurrency,
                SetExchangeRateDTO::getToCurrency, SetExchangeRateDTO::getDate,
                SetExchangeRateDTO::getRate).containsExactly(
                        tuple("EUR", "CHF", START, new BigDecimal("0.9312")),
                        tuple("EUR", "USD", START, new BigDecimal("1.1181")),
                        tuple("EUR", "CHF", END, new BigDecimal("0.933")),
                        tuple("EUR", "USD", END, new BigDecimal("1.1195")));
        assertThat(gateway.request).isEqualTo(List.of("EUR", Set.of("CHF", "USD"), START, END));
    }

    @Test
    void returnsNoRatesIfFrankfurterHasNone() {
        gateway.series = Optional.empty();

        assertThat(provider.rates("EUR", Set.of("USD"), START, END))
                .isEqualTo(new Rates(List.of(), null));
    }

    @Test
    void reportsTheLatestPublishedDateBeforeARangeWithoutRates() {
        final LocalDate christmas = LocalDate.of(2026, 12, 25);
        gateway.series = Optional.of(series("""
                {"amount":1.0,"base":"EUR","start_date":"2026-12-24","end_date":"2026-12-24",
                 "rates":{"2026-12-24":{"USD":1.1201}}}"""));

        final Rates rates = provider.rates("EUR", Set.of("USD"), christmas, christmas);

        assertThat(rates.rates()).isEmpty();
        assertThat(rates.latestDate()).isEqualTo(LocalDate.of(2026, 12, 24));
    }

    @Test
    void rejectsRatesOfAnotherBaseCurrency() {
        final FrankfurterTimeSeries series = series(SERIES);
        series.setBase("USD");

        assertThatThrownBy(() -> FrankfurterExchangeRateProvider.toRates(series, "EUR", START,
                END))
                .isInstanceOf(ExchangeRateProviderException.class)
                .hasMessageContaining("USD instead of EUR");
    }

    @Test
    void rejectsRatesForAnotherAmount() {
        final FrankfurterTimeSeries series = series(SERIES);
        series.setAmount(new BigDecimal("100"));

        assertThatThrownBy(() -> FrankfurterExchangeRateProvider.toRates(series, "EUR", START,
                END))
                .isInstanceOf(ExchangeRateProviderException.class)
                .hasMessageContaining("amount of 100");
    }

    @Test
    void rejectsInvalidDates() {
        final FrankfurterTimeSeries series = series(SERIES);
        series.setRates(Map.of("12.10.2026", Map.of("USD", new BigDecimal("1.1181"))));

        assertThatThrownBy(() -> FrankfurterExchangeRateProvider.toRates(series, "EUR", START,
                END))
                .isInstanceOf(ExchangeRateProviderException.class)
                .hasMessageContaining("12.10.2026");
    }

    private static class FakeGateway extends FrankfurterGateway {
        private Optional<FrankfurterTimeSeries> series = Optional.empty();
        private List<Object> request;

        FakeGateway() {
            super(null);
        }

        @Override
        public Optional<FrankfurterTimeSeries> timeSeries(final String baseCurrency,
                final Set<String> currencies, final LocalDate startDate,
                final LocalDate endDate) {
            request = List.of(baseCurrency, currencies, startDate, endDate);
            return series;
        }
    }
}
