package com.cycrilabs.vuestra.accounting.core.dividends.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendStatus;
import com.cycrilabs.vuestra.integrations.dividends.api.boundary.DividendDataProvider;
import com.cycrilabs.vuestra.integrations.dividends.api.entity.DividendEvent;
import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentIdentity;

/**
 * Dividend data provider of tests: answers with the events added per ticker, or fails with the
 * failure set for the ticker, and records the requests.
 */
class InMemoryDividendDataProvider implements DividendDataProvider {
    static final String ID = "in-memory";
    private static final DividendEventMapper MAPPER = new DividendEventMapperImpl();

    final Map<String, List<DividendEvent>> events = new HashMap<>();
    final Map<String, RuntimeException> failures = new HashMap<>();
    /**
     * Requests as ticker and {@code since} date, in the order they were made.
     */
    final List<Map.Entry<String, LocalDate>> requests = new ArrayList<>();
    boolean available = true;

    static DividendEvent event(final LocalDate exDate, final LocalDate paymentDate,
            final String amountPerShare, final DividendStatus status) {
        final DividendEvent event = new DividendEvent();
        event.setExDate(exDate);
        event.setPaymentDate(paymentDate);
        event.setAmountPerShare(new BigDecimal(amountPerShare));
        event.setStatus(com.cycrilabs.vuestra.integrations.dividends.api.entity.DividendStatus
                .valueOf(status.name()));
        return event;
    }

    /**
     * The {@link #event} as read by the synchronization.
     */
    static DividendEventDTO dto(final LocalDate exDate, final LocalDate paymentDate,
            final String amountPerShare, final DividendStatus status) {
        return MAPPER.toDTO(event(exDate, paymentDate, amountPerShare, status));
    }

    InMemoryDividendDataProvider add(final String ticker, final DividendEvent event) {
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
    public List<DividendEvent> dividends(final InstrumentIdentity identity,
            final LocalDate since) {
        requests.add(Map.entry(identity.ticker(), since));
        final RuntimeException failure = failures.get(identity.ticker());
        if (failure != null) {
            throw failure;
        }
        return events.getOrDefault(identity.ticker(), List.of())
                .stream()
                .filter(event -> !event.getExDate().isBefore(since))
                .toList();
    }
}
