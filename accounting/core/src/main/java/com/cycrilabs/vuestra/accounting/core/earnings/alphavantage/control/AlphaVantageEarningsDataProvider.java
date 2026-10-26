package com.cycrilabs.vuestra.accounting.core.earnings.alphavantage.control;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsAnnouncementTiming;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventStatus;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsRateLimitException;
import com.cycrilabs.vuestra.accounting.core.alphavantage.control.AlphaVantageException;
import com.cycrilabs.vuestra.accounting.core.alphavantage.control.AlphaVantageGateway;
import com.cycrilabs.vuestra.accounting.core.alphavantage.control.AlphaVantageSymbols;
import com.cycrilabs.vuestra.accounting.core.earnings.control.EarningsDataProvider;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

import io.quarkus.logging.Log;

/**
 * Earnings of the {@code EARNINGS} function of Alpha Vantage: the quarterly earnings of a symbol
 * with the last day of the quarter ({@code fiscalDateEnding}), the announcement date
 * ({@code reportedDate}) and time ({@code reportTime}: {@code pre-market} or
 * {@code post-market}), the reported and estimated EPS and the surprise. Alpha Vantage tells no
 * currency, no fiscal year and quarter and no revenue. Unknown values are returned as
 * {@code "None"}, an unknown symbol as an empty object. Without an API key, the provider is not
 * available.
 * <p>
 * The upcoming announcements are added from the {@link AlphaVantageEarningsCalendar earnings
 * calendar}, which also tells the currency of the estimate. An announcement of the calendar
 * replaces the quarter of the same last day of {@code EARNINGS} unless that is reported already,
 * since the calendar has the current date and estimate.
 * <p>
 * Alpha Vantage covers US listings, including the ADRs of foreign companies, see
 * {@link AlphaVantageSymbols}; the free API key allows 25 requests per day (checked in October
 * 2026).
 */
@ApplicationScoped
public class AlphaVantageEarningsDataProvider implements EarningsDataProvider {
    public static final String ID = "alpha-vantage";
    static final String FUNCTION = "EARNINGS";
    private static final String NONE = "None";

    private final AlphaVantageGateway gateway;
    private final AlphaVantageEarningsCalendar calendar;
    private final Clock clock;

    @Inject
    public AlphaVantageEarningsDataProvider(final AlphaVantageGateway gateway,
            final AlphaVantageEarningsCalendar calendar) {
        this(gateway, calendar, Clock.systemDefaultZone());
    }

    AlphaVantageEarningsDataProvider(final AlphaVantageGateway gateway,
            final AlphaVantageEarningsCalendar calendar, final Clock clock) {
        this.gateway = gateway;
        this.calendar = calendar;
        this.clock = clock;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean isAvailable() {
        return gateway.isConfigured();
    }

    @Override
    public List<EarningsEventDTO> earnings(final InstrumentIdentity identity,
            final LocalDate since) {
        final Optional<String> symbol = AlphaVantageSymbols.symbol(identity);
        if (symbol.isEmpty()) {
            Log.debugf("Alpha Vantage has no earnings of %s on %s", identity.ticker(),
                    identity.exchangeOperatingMic());
            return List.of();
        }
        final JsonObject response;
        try {
            response = gateway.query(FUNCTION, symbol.get());
        } catch (final AlphaVantageException e) {
            throw unavailable(e);
        }
        final List<EarningsEventDTO> events = new ArrayList<>(
                toEvents(symbol.get(), response, since, LocalDate.now(clock)));
        calendar.upcoming(symbol.get())
                .stream()
                .filter(upcoming -> !upcoming.getAnnouncementDate().isBefore(since))
                .forEach(upcoming -> add(events, upcoming));
        return events;
    }

    /**
     * Adds an announcement of the calendar to the events of {@code EARNINGS}: it replaces the
     * event of the same quarter unless that is reported, keeping its estimate if the calendar
     * has none.
     */
    static void add(final List<EarningsEventDTO> events, final EarningsEventDTO upcoming) {
        for (int i = 0; i < events.size(); i++) {
            final EarningsEventDTO event = events.get(i);
            if (event.getFiscalPeriodEnd() != null
                    && event.getFiscalPeriodEnd().equals(upcoming.getFiscalPeriodEnd())) {
                if (event.getReportedEps() == null) {
                    if (upcoming.getEstimatedEps() == null) {
                        upcoming.setEstimatedEps(event.getEstimatedEps());
                    }
                    events.set(i, upcoming);
                }
                return;
            }
        }
        events.add(upcoming);
    }

    static EarningsDataUnavailableException unavailable(final AlphaVantageException e) {
        return e.isRateLimited()
               ? new EarningsRateLimitException(e.getMessage())
               : new EarningsDataUnavailableException(e.getMessage(), e);
    }

    /**
     * The quarterly earnings of a response announced on or after {@code since}. Earnings with a
     * reported EPS or announced before today are {@code REPORTED}, the others
     * {@code UPCOMING}. Entries without a valid announcement date are skipped.
     *
     * @throws EarningsDataUnavailableException if the response has no list of quarterly
     *         earnings and is not the empty object of an unknown symbol
     */
    static List<EarningsEventDTO> toEvents(final String symbol, final JsonObject response,
            final LocalDate since, final LocalDate today) {
        final JsonValue data = response.get("quarterlyEarnings");
        if (data == null && response.isEmpty()) {
            return List.of();
        }
        if (data == null || data.getValueType() != JsonValue.ValueType.ARRAY) {
            throw new EarningsDataUnavailableException("Alpha Vantage answered " + FUNCTION
                    + " of " + symbol + " without a list of quarterly earnings");
        }
        final List<EarningsEventDTO> events = new ArrayList<>();
        for (final JsonValue value : (JsonArray) data) {
            if (value.getValueType() != JsonValue.ValueType.OBJECT) {
                continue;
            }
            final JsonObject entry = value.asJsonObject();
            final LocalDate announcementDate = date(entry, "reportedDate");
            if (announcementDate == null) {
                Log.warnf("Skipped the earnings %s of %s without valid announcement date",
                        entry, symbol);
                continue;
            }
            if (announcementDate.isBefore(since)) {
                continue;
            }
            final EarningsEventDTO event = new EarningsEventDTO();
            event.setFiscalPeriodEnd(date(entry, "fiscalDateEnding"));
            event.setAnnouncementDate(announcementDate);
            event.setAnnouncementTiming(timing(string(entry, "reportTime")));
            event.setEstimatedEps(amount(entry, "estimatedEPS"));
            event.setReportedEps(amount(entry, "reportedEPS"));
            event.setSurprise(amount(entry, "surprise"));
            event.setSurprisePercent(amount(entry, "surprisePercentage"));
            event.setStatus(event.getReportedEps() != null || announcementDate.isBefore(today)
                            ? EarningsEventStatus.REPORTED
                            : EarningsEventStatus.UPCOMING);
            events.add(event);
        }
        return events;
    }

    /**
     * The timing of a {@code reportTime} or {@code timeOfTheDay} of Alpha Vantage.
     */
    static EarningsAnnouncementTiming timing(final String value) {
        if (value == null) {
            return EarningsAnnouncementTiming.UNKNOWN;
        }
        return switch (value) {
            case "pre-market" -> EarningsAnnouncementTiming.BEFORE_MARKET_OPEN;
            case "post-market" -> EarningsAnnouncementTiming.AFTER_MARKET_CLOSE;
            default -> EarningsAnnouncementTiming.UNKNOWN;
        };
    }

    static LocalDate date(final String value) {
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (final DateTimeParseException e) {
            return null;
        }
    }

    static BigDecimal amount(final String value) {
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (final NumberFormatException e) {
            return null;
        }
    }

    /**
     * The text of a value; {@code null} if it is missing, blank or {@code "None"}.
     */
    static String text(final String value) {
        if (value == null) {
            return null;
        }
        final String text = value.trim();
        return text.isEmpty() || NONE.equals(text) ? null : text;
    }

    private static LocalDate date(final JsonObject entry, final String key) {
        return date(string(entry, key));
    }

    private static BigDecimal amount(final JsonObject entry, final String key) {
        return amount(string(entry, key));
    }

    private static String string(final JsonObject entry, final String key) {
        final JsonValue value = entry.get(key);
        return value != null && value.getValueType() == JsonValue.ValueType.STRING
               ? text(entry.getString(key))
               : null;
    }
}
