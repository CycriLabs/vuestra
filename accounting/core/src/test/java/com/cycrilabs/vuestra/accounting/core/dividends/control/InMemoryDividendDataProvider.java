package com.cycrilabs.vuestra.accounting.core.dividends.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendStatus;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

/**
 * Dividend data provider of tests: answers with the events added per ticker, or fails with the
 * failure set for the ticker, and records the requests.
 */
class InMemoryDividendDataProvider implements DividendDataProvider {
    static final String ID = "in-memory";

    final Map<String, List<DividendEventDTO>> events = new HashMap<>();
    final Map<String, RuntimeException> failures = new HashMap<>();
    /**
     * Requests as ticker and {@code since} date, in the order they were made.
     */
    final List<Map.Entry<String, LocalDate>> requests = new ArrayList<>();
    boolean available = true;

    static DividendEventDTO event(final LocalDate exDate, final LocalDate paymentDate,
            final String amountPerShare, final DividendStatus status) {
        final DividendEventDTO event = new DividendEventDTO();
        event.setExDate(exDate);
        event.setPaymentDate(paymentDate);
        event.setAmountPerShare(new BigDecimal(amountPerShare));
        event.setStatus(status);
        return event;
    }

    InMemoryDividendDataProvider add(final String ticker, final DividendEventDTO event) {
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
    public List<DividendEventDTO> dividends(final InstrumentIdentity identity,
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
