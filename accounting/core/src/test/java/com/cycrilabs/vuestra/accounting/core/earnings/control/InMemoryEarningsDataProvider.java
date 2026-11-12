package com.cycrilabs.vuestra.accounting.core.earnings.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.integrations.earnings.api.boundary.EarningsDataProvider;
import com.cycrilabs.vuestra.integrations.earnings.api.entity.EarningsEvent;
import com.cycrilabs.vuestra.integrations.earnings.api.entity.EarningsEventStatus;
import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentIdentity;

/**
 * Earnings data provider of tests: answers with the events added per ticker, or fails with the
 * failure set for the ticker, and records the requests.
 */
class InMemoryEarningsDataProvider implements EarningsDataProvider {
    static final String ID = "in-memory";
    private static final EarningsEventMapper MAPPER = new EarningsEventMapperImpl();

    final Map<String, List<EarningsEvent>> events = new HashMap<>();
    final Map<String, RuntimeException> failures = new HashMap<>();
    /**
     * Requests as ticker and {@code since} date, in the order they were made.
     */
    final List<Map.Entry<String, LocalDate>> requests = new ArrayList<>();
    boolean available = true;

    /**
     * A reported event if the reported EPS is given, an upcoming one otherwise.
     */
    static EarningsEvent event(final LocalDate fiscalPeriodEnd,
            final LocalDate announcementDate, final String estimatedEps,
            final String reportedEps) {
        final EarningsEvent event = new EarningsEvent();
        event.setFiscalPeriodEnd(fiscalPeriodEnd);
        event.setAnnouncementDate(announcementDate);
        event.setEstimatedEps(estimatedEps == null ? null : new BigDecimal(estimatedEps));
        event.setReportedEps(reportedEps == null ? null : new BigDecimal(reportedEps));
        event.setStatus(reportedEps == null
                        ? EarningsEventStatus.UPCOMING
                        : EarningsEventStatus.REPORTED);
        return event;
    }

    /**
     * The {@link #event} as read by the synchronization.
     */
    static EarningsEventDTO dto(final LocalDate fiscalPeriodEnd,
            final LocalDate announcementDate, final String estimatedEps,
            final String reportedEps) {
        return MAPPER.toDTO(event(fiscalPeriodEnd, announcementDate, estimatedEps, reportedEps));
    }

    InMemoryEarningsDataProvider add(final String ticker, final EarningsEvent event) {
        events.computeIfAbsent(ticker, key -> new ArrayList<>()).add(event);
        return this;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public List<EarningsEvent> earnings(final InstrumentIdentity identity,
            final LocalDate since) {
        requests.add(Map.entry(identity.ticker(), since));
        final RuntimeException failure = failures.get(identity.ticker());
        if (failure != null) {
            throw failure;
        }
        return events.getOrDefault(identity.ticker(), List.of())
                .stream()
                .filter(event -> !event.getAnnouncementDate().isBefore(since))
                .toList();
    }
}
