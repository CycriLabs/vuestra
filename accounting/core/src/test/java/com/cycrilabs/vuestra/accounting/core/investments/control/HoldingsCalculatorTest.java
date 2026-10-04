package com.cycrilabs.vuestra.accounting.core.investments.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter.Rate;
import com.cycrilabs.vuestra.accounting.core.investments.control.HoldingsCalculator.HoldingLine;
import com.cycrilabs.vuestra.accounting.core.investments.control.HoldingsCalculator.Result;
import com.cycrilabs.vuestra.accounting.core.investments.control.HoldingsCalculator.TradeLine;

class HoldingsCalculatorTest {
    private static final UUID ETF = UUID.randomUUID();
    private static final UUID STOCK = UUID.randomUUID();
    private static final LocalDate D1 = LocalDate.of(2026, 3, 2);
    private static final LocalDate D2 = D1.plusDays(1);
    private static final LocalDate D3 = D1.plusDays(2);

    private static BigDecimal amount(final String value) {
        return new BigDecimal(value);
    }

    @Test
    void valuesPositionsWithTheLatestPriceOrTheTradePrice() {
        final NavigableMap<LocalDate, BigDecimal> etfPrices = new TreeMap<>();
        etfPrices.put(D2, amount("105"));
        final CurrencyConverter converter = CurrencyConverter.of(
                List.of(new Rate("USD", "EUR", D1, amount("0.5"))));

        final Result result = HoldingsCalculator.calculate(List.of(
                        new TradeLine(D1, ETF, "EUR", amount("10"), amount("100")),
                        new TradeLine(D1, STOCK, "USD", amount("2"), amount("50")),
                        new TradeLine(D3, ETF, "EUR", amount("-10"), amount("110"))),
                Map.of(ETF, etfPrices), converter, "EUR", D3);

        // day 1: trade prices, the stock converted from USD
        assertThat(result.values().get(D1)).isEqualByComparingTo("1050");
        // day 2: the known ETF price
        assertThat(result.values().get(D2)).isEqualByComparingTo("1100");
        // day 3: the ETF position is closed and no longer listed
        assertThat(result.values().get(D3)).isEqualByComparingTo("50");
        assertThat(result.holdings()).filteredOn(line -> line.date().equals(D3))
                .extracting(HoldingLine::securityId).containsExactly(STOCK);
        assertThat(result.holdings()).filteredOn(line -> line.date().equals(D2)
                        && line.securityId().equals(ETF))
                .singleElement()
                .satisfies(line -> assertThat(line.amount()).isEqualByComparingTo("1050"));
    }

    @Test
    void returnsNoHoldingsWithoutTrades() {
        final Result result = HoldingsCalculator.calculate(List.of(), Map.of(),
                CurrencyConverter.of(List.of()), "EUR", D3);

        assertThat(result.holdings()).isEmpty();
        assertThat(result.values()).isEmpty();
    }
}
