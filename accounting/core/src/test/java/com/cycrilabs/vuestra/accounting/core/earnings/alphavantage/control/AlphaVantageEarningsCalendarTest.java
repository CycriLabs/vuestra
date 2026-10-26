package com.cycrilabs.vuestra.accounting.core.earnings.alphavantage.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsAnnouncementTiming;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException;

/**
 * Tests against an excerpt of the earnings calendar recorded from Alpha Vantage in October 2026.
 */
class AlphaVantageEarningsCalendarTest {
    private static String read(final String name) {
        try (InputStream in = AlphaVantageEarningsCalendarTest.class
                .getResourceAsStream("/alpha-vantage/" + name)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    void readsTheAnnouncementsBySymbol() {
        final Map<String, List<AlphaVantageEarningsCalendar.Entry>> entries =
                AlphaVantageEarningsCalendar.parse(read("earnings-calendar.csv"));

        assertThat(entries).containsOnlyKeys("ARLP", "BLX", "KO", "MSFT", "AAPL", "GCT");
        assertThat(entries.get("MSFT")).containsExactly(new AlphaVantageEarningsCalendar.Entry(
                LocalDate.of(2026, 10, 28), LocalDate.of(2026, 9, 30), new BigDecimal("4.71"),
                "USD", EarningsAnnouncementTiming.AFTER_MARKET_CLOSE));
        assertThat(entries.get("ARLP")).extracting(AlphaVantageEarningsCalendar.Entry::timing)
                .containsExactly(EarningsAnnouncementTiming.BEFORE_MARKET_OPEN);
        assertThat(entries.get("BLX")).extracting(AlphaVantageEarningsCalendar.Entry::estimate)
                .containsOnlyNulls();
        assertThat(entries.get("GCT")).extracting(AlphaVantageEarningsCalendar.Entry::timing)
                .containsExactly(EarningsAnnouncementTiming.UNKNOWN);
    }

    @Test
    void ordersTheAnnouncementsOfASymbolAndSkipsInvalidOnes() {
        final Map<String, List<AlphaVantageEarningsCalendar.Entry>> entries =
                AlphaVantageEarningsCalendar.parse("""
                        symbol,name,reportDate,fiscalDateEnding,estimate,currency,timeOfTheDay
                        IBM,IBM,2027-04-21,2027-03-31,1.9,USD,post-market
                        IBM,IBM,2027-01-27,2026-12-31,4.3,USD,post-market
                        IBM,IBM,,2027-06-30,2.9,USD,
                        ,NOBODY,2027-01-27,2026-12-31,4.3,USD,
                        """);

        assertThat(entries).containsOnlyKeys("IBM");
        assertThat(entries.get("IBM"))
                .extracting(AlphaVantageEarningsCalendar.Entry::reportDate,
                        AlphaVantageEarningsCalendar.Entry::fiscalDateEnding)
                .containsExactly(tuple(LocalDate.of(2027, 1, 27), LocalDate.of(2026, 12, 31)),
                        tuple(LocalDate.of(2027, 4, 21), LocalDate.of(2027, 3, 31)));
    }

    @Test
    void readsAnEmptyCalendar() {
        assertThat(AlphaVantageEarningsCalendar.parse(read("earnings-calendar-empty.csv")))
                .isEmpty();
    }

    @Test
    void rejectsACalendarWithoutSymbolOrReportDate() {
        assertThatThrownBy(() -> AlphaVantageEarningsCalendar.parse("a,b\n1,2"))
                .isInstanceOf(EarningsDataUnavailableException.class)
                .hasMessage("Alpha Vantage answered EARNINGS_CALENDAR without the columns "
                        + "symbol and reportDate");
    }
}
