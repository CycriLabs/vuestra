package com.cycrilabs.vuestra.accounting.core.earnings.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsAnnouncementTiming;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventStatus;
import com.cycrilabs.vuestra.accounting.core.earnings.entity.EarningsEvent;

class EarningsMergeTest {
    private static final LocalDate PERIOD_END = LocalDate.of(2026, 9, 30);
    private static final LocalDate ANNOUNCED = LocalDate.of(2026, 10, 21);
    private static final Instant EARLIER = Instant.parse("2026-10-01T05:00:00Z");
    private static final Instant NOW = Instant.parse("2026-10-22T05:00:00Z");

    private static EarningsEvent upcoming() {
        final EarningsEvent stored = new EarningsEvent();
        stored.setFiscalPeriodEnd(PERIOD_END);
        stored.setAnnouncementDate(ANNOUNCED);
        stored.setAnnouncementTiming(EarningsAnnouncementTiming.AFTER_MARKET_CLOSE);
        stored.setEstimatedEps(new BigDecimal("2.880000"));
        stored.setCurrency("USD");
        stored.setStatus(EarningsEventStatus.UPCOMING);
        stored.setProvider("old");
        stored.setRetrievedAt(EARLIER);
        return stored;
    }

    private static EarningsEvent reported() {
        final EarningsEvent stored = upcoming();
        stored.setReportedEps(new BigDecimal("2.950000"));
        stored.setSurprise(new BigDecimal("0.070000"));
        stored.setSurprisePercent(new BigDecimal("2.430600"));
        stored.setStatus(EarningsEventStatus.REPORTED);
        return stored;
    }

    private static EarningsEventDTO event(final LocalDate announcementDate,
            final String estimatedEps, final String reportedEps) {
        final EarningsEventDTO event = InMemoryEarningsDataProvider.event(PERIOD_END,
                announcementDate, estimatedEps, reportedEps);
        event.setAnnouncementTiming(EarningsAnnouncementTiming.AFTER_MARKET_CLOSE);
        return event;
    }

    private static EarningsEventDTO withoutPeriodEnd(final EarningsEventDTO event) {
        event.setFiscalPeriodEnd(null);
        return event;
    }

    @Test
    void replacesAnUpcomingEventByItsReportedVersion() {
        final EarningsEvent stored = upcoming();

        final EarningsMerge.Result result = EarningsMerge.apply(
                event(ANNOUNCED, "2.88", "2.95"), stored, "fake", NOW);

        assertThat(result).isEqualTo(EarningsMerge.Result.UPDATED);
        assertThat(stored.getStatus()).isEqualTo(EarningsEventStatus.REPORTED);
        assertThat(stored.getReportedEps()).isEqualByComparingTo("2.95");
        assertThat(stored.getProvider()).isEqualTo("fake");
        assertThat(stored.getRetrievedAt()).isEqualTo(NOW);
    }

    @Test
    void neverTurnsAReportedEventBackIntoAnUpcomingOne() {
        final EarningsEvent stored = reported();

        final EarningsMerge.Result result = EarningsMerge.apply(
                event(ANNOUNCED.plusDays(2), "2.90", null), stored, "fake", NOW);

        assertThat(result).isEqualTo(EarningsMerge.Result.UPDATED);
        assertThat(stored.getStatus()).isEqualTo(EarningsEventStatus.REPORTED);
        assertThat(stored.getAnnouncementDate()).isEqualTo(ANNOUNCED);
        assertThat(stored.getEstimatedEps()).isEqualByComparingTo("2.90");
    }

    @Test
    void keepsTheReportedValuesALaterResponseOmits() {
        final EarningsEvent stored = reported();
        final EarningsEventDTO event = event(ANNOUNCED, null, null);
        event.setStatus(EarningsEventStatus.REPORTED);
        event.setAnnouncementTiming(EarningsAnnouncementTiming.UNKNOWN);

        final EarningsMerge.Result result = EarningsMerge.apply(event, stored, "fake", NOW);

        assertThat(result).isEqualTo(EarningsMerge.Result.UNCHANGED);
        assertThat(stored.getEstimatedEps()).isEqualByComparingTo("2.88");
        assertThat(stored.getReportedEps()).isEqualByComparingTo("2.95");
        assertThat(stored.getSurprisePercent()).isEqualByComparingTo("2.4306");
        assertThat(stored.getAnnouncementTiming())
                .isEqualTo(EarningsAnnouncementTiming.AFTER_MARKET_CLOSE);
        assertThat(stored.getRetrievedAt()).isEqualTo(NOW);
    }

    @Test
    void movesTheAnnouncementDateOfAnUpcomingEvent() {
        final EarningsEvent stored = upcoming();

        final EarningsMerge.Result result = EarningsMerge.apply(
                event(ANNOUNCED.plusDays(7), "2.88", null), stored, "fake", NOW);

        assertThat(result).isEqualTo(EarningsMerge.Result.UPDATED);
        assertThat(stored.getAnnouncementDate()).isEqualTo(ANNOUNCED.plusDays(7));
    }

    @Test
    void ignoresTheScaleOfAmounts() {
        final EarningsEvent stored = upcoming();

        assertThat(EarningsMerge.apply(event(ANNOUNCED, "2.88", null), stored, "fake", NOW))
                .isEqualTo(EarningsMerge.Result.UNCHANGED);
    }

    @Test
    void takesOverTheFiscalQuarterOfAProviderThatTellsIt() {
        final EarningsEvent stored = upcoming();
        final EarningsEventDTO event = event(ANNOUNCED, "2.88", null);
        event.setFiscalYear(2026);
        event.setFiscalQuarter(3);

        EarningsMerge.apply(event, stored, "fake", NOW);

        assertThat(stored.getFiscalYear()).isEqualTo(2026);
        assertThat(stored.getFiscalQuarter()).isEqualTo(3);
        assertThat(stored.getFiscalPeriodEnd()).isEqualTo(PERIOD_END);
    }

    @Test
    void findsTheStoredEventOfTheSamePeriodEnd() {
        final EarningsEvent previous = reported();
        previous.setFiscalPeriodEnd(LocalDate.of(2026, 6, 30));
        previous.setAnnouncementDate(LocalDate.of(2026, 7, 22));
        final EarningsEvent current = upcoming();

        assertThat(EarningsMerge.find(List.of(previous, current),
                event(ANNOUNCED.plusDays(60), null, "2.95"))).containsSame(current);
    }

    @Test
    void findsTheStoredEventOfTheSameFiscalQuarter() {
        final EarningsEvent stored = upcoming();
        stored.setFiscalPeriodEnd(null);
        stored.setFiscalYear(2026);
        stored.setFiscalQuarter(3);
        final EarningsEventDTO event = withoutPeriodEnd(event(ANNOUNCED.plusDays(60), null,
                "2.95"));
        event.setFiscalYear(2026);
        event.setFiscalQuarter(3);

        assertThat(EarningsMerge.find(List.of(stored), event)).containsSame(stored);
    }

    @Test
    void findsAnUpcomingEventOfUnknownQuarterByItsAnnouncementDate() {
        final EarningsEvent stored = upcoming();
        stored.setFiscalPeriodEnd(null);
        final EarningsEventDTO event = event(ANNOUNCED.plusDays(10), null, "2.95");
        event.setFiscalYear(2026);
        event.setFiscalQuarter(3);

        assertThat(EarningsMerge.find(List.of(stored), event)).containsSame(stored);
    }

    @Test
    void findsAReportedEventOfAnotherProviderAnnouncedOnTheSameDay() {
        final EarningsEvent stored = reported();
        final EarningsEventDTO event = withoutPeriodEnd(event(ANNOUNCED, "2.88", "2.95"));
        event.setFiscalYear(2026);
        event.setFiscalQuarter(3);

        assertThat(EarningsMerge.find(List.of(stored), event)).containsSame(stored);
    }

    @Test
    void separatesReportedEventsOfUnknownQuarterAnnouncedOnOtherDays() {
        final EarningsEvent stored = reported();
        stored.setFiscalPeriodEnd(null);

        assertThat(EarningsMerge.find(List.of(stored),
                withoutPeriodEnd(event(ANNOUNCED.plusDays(10), "2.88", "2.95")))).isEmpty();
    }

    @Test
    void separatesEventsOfOtherQuarters() {
        final EarningsEvent stored = upcoming();
        final EarningsEventDTO next = InMemoryEarningsDataProvider.event(
                LocalDate.of(2026, 12, 31), ANNOUNCED.plusDays(20), "4.31", null);

        assertThat(EarningsMerge.find(List.of(stored), next)).isEmpty();
    }

    @Test
    void separatesEventsOfUnknownQuarterAnnouncedMonthsApart() {
        final EarningsEvent stored = upcoming();
        stored.setFiscalPeriodEnd(null);

        assertThat(EarningsMerge.find(new ArrayList<>(List.of(stored)),
                withoutPeriodEnd(event(ANNOUNCED.plusDays(91), "4.31", null)))).isEmpty();
    }
}
