package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StatisticsInterval;

class StatisticsPeriodTest {
    private static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");
    private static final ZoneId UTC = ZoneId.of("UTC");

    @Test
    void theDayIsTheOneOfTheTimeZone() {
        final Instant late = Instant.parse("2026-11-02T23:30:00Z");

        assertThat(days("2026-11-01T00:00:00Z", "2026-11-05T00:00:00Z", UTC).startOf(late))
                .isEqualTo("2026-11-02");
        assertThat(days("2026-11-01T00:00:00Z", "2026-11-05T00:00:00Z", BERLIN).startOf(late))
                .isEqualTo("2026-11-03");
    }

    @Test
    void theEndIsExclusive() {
        assertThat(days("2026-11-01T23:00:00Z", "2026-11-03T23:00:00Z", BERLIN).starts())
                .containsExactly(LocalDate.parse("2026-11-02"), LocalDate.parse("2026-11-03"));
        assertThat(days("2026-11-01T23:00:00Z", "2026-11-03T23:00:00.001Z", BERLIN).starts())
                .hasSize(3);
    }

    @Test
    void theDayOfTheChangeToSummerTimeHas23Hours() {
        final StatisticsPeriod period =
                days("2026-03-27T23:00:00Z", "2026-03-30T22:00:00Z", BERLIN);

        assertThat(period.starts()).containsExactly(LocalDate.parse("2026-03-28"),
                LocalDate.parse("2026-03-29"), LocalDate.parse("2026-03-30"));
        assertThat(period.startOf(Instant.parse("2026-03-28T23:00:00Z"))).isEqualTo("2026-03-29");
        assertThat(period.startOf(Instant.parse("2026-03-29T21:59:59Z"))).isEqualTo("2026-03-29");
        assertThat(period.startOf(Instant.parse("2026-03-29T22:00:00Z"))).isEqualTo("2026-03-30");
    }

    @Test
    void theDayOfTheChangeFromSummerTimeHas25Hours() {
        final StatisticsPeriod period =
                days("2026-10-23T22:00:00Z", "2026-10-26T23:00:00Z", BERLIN);

        assertThat(period.starts()).containsExactly(LocalDate.parse("2026-10-24"),
                LocalDate.parse("2026-10-25"), LocalDate.parse("2026-10-26"));
        assertThat(period.startOf(Instant.parse("2026-10-24T22:00:00Z"))).isEqualTo("2026-10-25");
        assertThat(period.startOf(Instant.parse("2026-10-25T22:59:59Z"))).isEqualTo("2026-10-25");
        assertThat(period.startOf(Instant.parse("2026-10-25T23:00:00Z"))).isEqualTo("2026-10-26");
    }

    @Test
    void weeksStartOnMondayAlsoBeforeThePeriodAndAcrossTheYear() {
        final StatisticsPeriod period = new StatisticsPeriod(
                Instant.parse("2026-12-26T23:00:00Z"), Instant.parse("2027-01-04T23:00:00Z"),
                StatisticsInterval.WEEK, BERLIN);

        assertThat(period.starts()).containsExactly(LocalDate.parse("2026-12-21"),
                LocalDate.parse("2026-12-28"), LocalDate.parse("2027-01-04"));
        assertThat(period.startOf(Instant.parse("2027-01-03T22:59:59Z"))).isEqualTo("2026-12-28");
        assertThat(period.startOf(Instant.parse("2027-01-03T23:00:00Z"))).isEqualTo("2027-01-04");
    }

    private static StatisticsPeriod days(final String from, final String to,
            final ZoneId timeZone) {
        return new StatisticsPeriod(Instant.parse(from), Instant.parse(to),
                StatisticsInterval.DAY, timeZone);
    }
}
