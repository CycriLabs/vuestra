package com.cycrilabs.vuestra.accounting.core.earnings.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsAnnouncementTiming;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarEventDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventStatus;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsScope;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSecurityDTO;
import com.cycrilabs.vuestra.accounting.core.earnings.entity.EarningsEvent;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;

class EarningsCalendarCalculatorTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 10, 26);
    private static final LocalDate FROM = LocalDate.of(2026, 7, 26);
    private static final LocalDate TO = LocalDate.of(2027, 1, 26);
    private static final LocalDateTime LAST_SUCCESS = LocalDateTime.of(2026, 10, 26, 6, 30);

    private final Security ibm = security("IBM", "US4592001014", "XNYS");
    private final Security sap = security("SAP", "DE0007164600", "XETR");
    private final Security alv = security("ALV", "DE0008404005", "XETR");
    private final Security msft = security("MSFT", "US5949181045", "XNAS");
    private final List<EarningsEvent> events = new ArrayList<>();

    private static Security security(final String ticker, final String isin, final String mic) {
        final Security security = new Security();
        security.setId(UUID.randomUUID());
        security.setTicker(ticker);
        security.setName(ticker + " Inc.");
        security.setIsin(isin);
        security.setExchangeOperatingMic(mic);
        return security;
    }

    private EarningsEvent event(final Security security, final String announced,
            final String estimate, final String reported) {
        final EarningsEvent event = new EarningsEvent();
        event.setId(UUID.randomUUID());
        event.setSecurity(security);
        event.setAnnouncementDate(LocalDate.parse(announced));
        event.setAnnouncementTiming(EarningsAnnouncementTiming.UNKNOWN);
        event.setEstimatedEps(estimate == null ? null : new BigDecimal(estimate));
        event.setReportedEps(reported == null ? null : new BigDecimal(reported));
        event.setStatus(reported == null
                        ? EarningsEventStatus.UPCOMING
                        : EarningsEventStatus.REPORTED);
        event.setCurrency("USD");
        events.add(event);
        return event;
    }

    /**
     * IBM and SAP are watched, SAP and ALV owned; MSFT is neither.
     */
    private EarningsCalendarDTO calculate(final EarningsScope scope) {
        return EarningsCalendarCalculator.calculate(EarningsCalendarCalculator.Input.builder()
                .from(FROM)
                .to(TO)
                .scope(scope)
                .today(TODAY)
                .watched(Set.of(ibm.getId(), sap.getId()))
                .owned(Set.of(sap.getId(), alv.getId()))
                .securities(List.of(ibm, sap, alv, msft))
                .events(events)
                .securityIdsWithEvents(Set.copyOf(events.stream()
                        .map(event -> event.getSecurity().getId())
                        .toList()))
                .lastSuccessAt(LAST_SUCCESS)
                .build());
    }

    @Test
    void showsTheEventsOfWatchedAndOwnedSecuritiesInChronologicalOrder() {
        event(sap, "2026-10-22", "1.70", "1.78");
        event(ibm, "2027-01-21", "4.31", null);
        event(ibm, "2026-10-21", "2.88", "2.95");
        event(alv, "2026-11-12", "8.71", null);
        event(msft, "2026-10-28", "4.71", null);

        final EarningsCalendarDTO result = calculate(EarningsScope.ALL);

        assertThat(result.getEvents())
                .extracting(EarningsCalendarEventDTO::getTicker,
                        EarningsCalendarEventDTO::getAnnouncementDate,
                        EarningsCalendarEventDTO::isWatched, EarningsCalendarEventDTO::isOwned)
                .containsExactly(
                        tuple("IBM", LocalDate.of(2026, 10, 21), true, false),
                        tuple("SAP", LocalDate.of(2026, 10, 22), true, true),
                        tuple("ALV", LocalDate.of(2026, 11, 12), false, true),
                        tuple("IBM", LocalDate.of(2027, 1, 21), true, false));
        assertThat(result.getFrom()).isEqualTo(FROM);
        assertThat(result.getTo()).isEqualTo(TO);
        assertThat(result.getScope()).isEqualTo(EarningsScope.ALL);
        assertThat(result.getLastSuccessAt()).isEqualTo(LAST_SUCCESS);
    }

    @Test
    void showsAnEventOfAWatchedAndOwnedSecurityOnce() {
        event(sap, "2026-10-22", "1.70", "1.78");

        assertThat(calculate(EarningsScope.ALL).getEvents()).singleElement()
                .extracting(EarningsCalendarEventDTO::isWatched,
                        EarningsCalendarEventDTO::isOwned)
                .containsExactly(true, true);
    }

    @Test
    void filtersByScope() {
        event(sap, "2026-10-22", "1.70", "1.78");
        event(ibm, "2026-10-21", "2.88", "2.95");
        event(alv, "2026-11-12", "8.71", null);

        assertThat(calculate(EarningsScope.WATCHED).getEvents())
                .extracting(EarningsCalendarEventDTO::getTicker)
                .containsExactly("IBM", "SAP");
        assertThat(calculate(EarningsScope.OWNED).getEvents())
                .extracting(EarningsCalendarEventDTO::getTicker)
                .containsExactly("SAP", "ALV");
    }

    @Test
    void leavesOutEventsOutsideOfThePeriod() {
        event(ibm, "2026-07-22", "2.93", "2.93");
        event(ibm, "2026-07-26", "2.93", "2.93");
        event(ibm, "2027-01-26", "4.31", null);
        event(ibm, "2027-01-27", "4.31", null);

        assertThat(calculate(EarningsScope.ALL).getEvents())
                .extracting(EarningsCalendarEventDTO::getAnnouncementDate)
                .containsExactly(FROM, TO);
    }

    @Test
    void derivesTheStatusFromTheReportedEpsAndTheDate() {
        event(ibm, "2026-10-21", "2.88", "2.95");
        event(sap, "2026-10-25", "1.70", null);
        event(alv, "2026-10-26", "8.71", null);
        final EarningsEvent reportedWithoutEps = event(msft, "2026-10-26", null, null);
        reportedWithoutEps.setStatus(EarningsEventStatus.REPORTED);
        final EarningsCalendarDTO result = EarningsCalendarCalculator.calculate(
                EarningsCalendarCalculator.Input.builder()
                        .from(FROM)
                        .to(TO)
                        .scope(EarningsScope.ALL)
                        .today(TODAY)
                        .watched(Set.of(ibm.getId(), sap.getId(), alv.getId(), msft.getId()))
                        .owned(Set.of())
                        .securities(List.of(ibm, sap, alv, msft))
                        .events(events)
                        .securityIdsWithEvents(Set.of())
                        .build());

        assertThat(result.getEvents())
                .extracting(EarningsCalendarEventDTO::getTicker,
                        EarningsCalendarEventDTO::getStatus)
                .containsExactly(tuple("IBM", EarningsEventStatus.REPORTED),
                        tuple("SAP", EarningsEventStatus.REPORTED),
                        tuple("ALV", EarningsEventStatus.UPCOMING),
                        tuple("MSFT", EarningsEventStatus.REPORTED));
    }

    @Test
    void mapsTheValuesOfAnEvent() {
        final EarningsEvent event = event(ibm, "2026-10-21", "2.88", "2.95");
        event.setFiscalYear(2026);
        event.setFiscalQuarter(3);
        event.setFiscalPeriodEnd(LocalDate.of(2026, 9, 30));
        event.setAnnouncementTiming(EarningsAnnouncementTiming.AFTER_MARKET_CLOSE);
        event.setSurprise(new BigDecimal("0.07"));
        event.setSurprisePercent(new BigDecimal("2.4306"));
        event.setEstimatedRevenue(new BigDecimal("17470000000"));
        event.setReportedRevenue(new BigDecimal("17560000000"));

        assertThat(calculate(EarningsScope.ALL).getEvents()).singleElement()
                .satisfies(dto -> {
                    assertThat(dto.getId()).isEqualTo(event.getId());
                    assertThat(dto.getSecurityId()).isEqualTo(ibm.getId());
                    assertThat(dto.getName()).isEqualTo("IBM Inc.");
                    assertThat(dto.getIsin()).isEqualTo("US4592001014");
                    assertThat(dto.getExchangeOperatingMic()).isEqualTo("XNYS");
                    assertThat(dto.getFiscalPeriod()).isEqualTo("Q3 2026");
                    assertThat(dto.getFiscalPeriodEnd()).isEqualTo(LocalDate.of(2026, 9, 30));
                    assertThat(dto.getAnnouncementTiming())
                            .isEqualTo(EarningsAnnouncementTiming.AFTER_MARKET_CLOSE);
                    assertThat(dto.getEstimatedEps()).isEqualByComparingTo("2.88");
                    assertThat(dto.getReportedEps()).isEqualByComparingTo("2.95");
                    assertThat(dto.getSurprisePercent()).isEqualByComparingTo("2.4306");
                    assertThat(dto.getReportedRevenue()).isEqualByComparingTo("17560000000");
                    assertThat(dto.getCurrency()).isEqualTo("USD");
                });
    }

    @Test
    void listsTheSecuritiesOfTheScopeWithoutAnyStoredEvent() {
        event(ibm, "2026-10-21", "2.88", "2.95");

        assertThat(calculate(EarningsScope.ALL).getSecuritiesWithoutData())
                .extracting(EarningsSecurityDTO::getTicker, EarningsSecurityDTO::isWatched,
                        EarningsSecurityDTO::isOwned)
                .containsExactly(tuple("ALV", false, true), tuple("SAP", true, true));
        assertThat(calculate(EarningsScope.WATCHED).getSecuritiesWithoutData())
                .extracting(EarningsSecurityDTO::getTicker)
                .containsExactly("SAP");
    }

    @Test
    void doesNotListASecurityWhoseEventsAreOutsideOfThePeriodAsWithoutData() {
        event(ibm, "2025-10-22", "2.45", "2.65");

        final EarningsCalendarDTO result = calculate(EarningsScope.WATCHED);

        assertThat(result.getEvents()).isEmpty();
        assertThat(result.getSecuritiesWithoutData())
                .extracting(EarningsSecurityDTO::getTicker)
                .containsExactly("SAP");
    }

    @Test
    void selectsTheSecuritiesOfTheScope() {
        final UUID watched = UUID.randomUUID();
        final UUID both = UUID.randomUUID();
        final UUID owned = UUID.randomUUID();

        assertThat(EarningsCalendarCalculator.select(EarningsScope.ALL, Set.of(watched, both),
                Set.of(both, owned))).containsExactlyInAnyOrder(watched, both, owned);
        assertThat(EarningsCalendarCalculator.select(EarningsScope.WATCHED,
                Set.of(watched, both), Set.of(both, owned))).containsExactlyInAnyOrder(watched,
                both);
        assertThat(EarningsCalendarCalculator.select(EarningsScope.OWNED, Set.of(watched, both),
                Set.of(both, owned))).containsExactlyInAnyOrder(both, owned);
    }
}
