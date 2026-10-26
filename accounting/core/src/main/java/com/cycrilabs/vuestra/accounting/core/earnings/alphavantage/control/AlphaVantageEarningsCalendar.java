package com.cycrilabs.vuestra.accounting.core.earnings.alphavantage.control;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsAnnouncementTiming;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventStatus;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsRateLimitException;
import com.cycrilabs.vuestra.accounting.core.alphavantage.control.AlphaVantageException;
import com.cycrilabs.vuestra.accounting.core.alphavantage.control.AlphaVantageGateway;

import io.quarkus.logging.Log;

/**
 * Upcoming earnings announcements of the {@code EARNINGS_CALENDAR} function of Alpha Vantage, a
 * CSV with the columns {@code symbol, name, reportDate, fiscalDateEnding, estimate, currency,
 * timeOfTheDay}. The calendar of the whole market is read once per refresh interval and kept,
 * so the upcoming announcements cost one request per interval instead of one per security.
 * <p>
 * If the calendar cannot be read, the announcements are left out and the calendar is read again
 * after {@link #RETRY_INTERVAL}, so a failure does not cost a request per security; an exhausted
 * request quota is reported, since further requests would be rejected as well.
 */
@ApplicationScoped
public class AlphaVantageEarningsCalendar {
    static final String FUNCTION = "EARNINGS_CALENDAR";
    static final Duration RETRY_INTERVAL = Duration.ofMinutes(15);

    private final AlphaVantageGateway gateway;
    private final AlphaVantageEarningsConfig config;
    private final Clock clock;
    /**
     * Entries of the calendar by symbol; {@code null} until the calendar was read.
     */
    private Map<String, List<Entry>> entries;
    /**
     * Time the calendar was last read or the last attempt failed.
     */
    private Instant readAt;

    @Inject
    public AlphaVantageEarningsCalendar(final AlphaVantageGateway gateway,
            final AlphaVantageEarningsConfig config) {
        this(gateway, config, Clock.systemDefaultZone());
    }

    AlphaVantageEarningsCalendar(final AlphaVantageGateway gateway,
            final AlphaVantageEarningsConfig config, final Clock clock) {
        this.gateway = gateway;
        this.config = config;
        this.clock = clock;
    }

    /**
     * The upcoming announcements of a symbol, ordered by date; empty if the calendar has none or
     * cannot be read.
     *
     * @throws EarningsRateLimitException if the request quota of Alpha Vantage is exhausted
     */
    public synchronized List<EarningsEventDTO> upcoming(final String symbol) {
        final Instant now = Instant.now(clock);
        final Duration interval = entries == null
                                  ? RETRY_INTERVAL
                                  : config.calendarRefreshInterval();
        if (readAt == null || now.isAfter(readAt.plus(interval))) {
            read(now);
        }
        if (entries == null) {
            return List.of();
        }
        return entries.getOrDefault(symbol, List.of())
                .stream()
                .map(Entry::toEvent)
                .toList();
    }

    private void read(final Instant now) {
        readAt = now;
        try {
            entries = parse(gateway.download(FUNCTION, Map.of("horizon", config.horizon())));
        } catch (final AlphaVantageException e) {
            if (e.isRateLimited()) {
                readAt = null;
                throw new EarningsRateLimitException(e.getMessage());
            }
            failed(e);
        } catch (final EarningsDataUnavailableException e) {
            failed(e);
        }
    }

    private void failed(final RuntimeException e) {
        Log.warnf("The earnings calendar of Alpha Vantage could not be read, upcoming "
                + "announcements are left out: %s", e.getMessage());
        entries = null;
    }

    /**
     * The entries of the calendar by symbol. Entries without symbol or valid report date are
     * skipped.
     *
     * @throws EarningsDataUnavailableException if the CSV lacks the symbol or report date
     */
    static Map<String, List<Entry>> parse(final String csv) {
        final List<List<String>> rows = Csv.parse(csv);
        final Map<String, List<Entry>> entries = new HashMap<>();
        if (rows.isEmpty()) {
            return entries;
        }
        final List<String> header = rows.get(0);
        final int symbol = header.indexOf("symbol");
        final int reportDate = header.indexOf("reportDate");
        final int fiscalDateEnding = header.indexOf("fiscalDateEnding");
        final int estimate = header.indexOf("estimate");
        final int currency = header.indexOf("currency");
        final int timeOfTheDay = header.indexOf("timeOfTheDay");
        if (symbol < 0 || reportDate < 0) {
            throw new EarningsDataUnavailableException("Alpha Vantage answered " + FUNCTION
                    + " without the columns symbol and reportDate");
        }
        for (final List<String> row : rows.subList(1, rows.size())) {
            final String ticker = value(row, symbol);
            final LocalDate date = AlphaVantageEarningsDataProvider.date(value(row, reportDate));
            if (ticker == null || date == null) {
                continue;
            }
            final String code = value(row, currency);
            entries.computeIfAbsent(ticker, key -> new ArrayList<>()).add(new Entry(date,
                    AlphaVantageEarningsDataProvider.date(value(row, fiscalDateEnding)),
                    AlphaVantageEarningsDataProvider.amount(value(row, estimate)),
                    code != null && code.matches("[A-Z]{3}") ? code : null,
                    AlphaVantageEarningsDataProvider.timing(value(row, timeOfTheDay))));
        }
        entries.values().forEach(list -> list.sort(Comparator.comparing(Entry::reportDate)));
        return entries;
    }

    /**
     * The text of a column of a row; {@code null} if the row has no such column or it is blank
     * or {@code "None"}.
     */
    private static String value(final List<String> row, final int index) {
        return index >= 0 && index < row.size()
               ? AlphaVantageEarningsDataProvider.text(row.get(index))
               : null;
    }

    /**
     * An announcement of the calendar.
     */
    record Entry(LocalDate reportDate, LocalDate fiscalDateEnding, BigDecimal estimate,
                 String currency, EarningsAnnouncementTiming timing) {
        EarningsEventDTO toEvent() {
            final EarningsEventDTO event = new EarningsEventDTO();
            event.setFiscalPeriodEnd(fiscalDateEnding);
            event.setAnnouncementDate(reportDate);
            event.setAnnouncementTiming(timing);
            event.setEstimatedEps(estimate);
            event.setCurrency(currency);
            event.setStatus(EarningsEventStatus.UPCOMING);
            return event;
        }
    }
}
