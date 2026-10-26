package com.cycrilabs.vuestra.accounting.core.earnings.eulerpool.control;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonArray;
import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsAnnouncementTiming;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventStatus;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsRateLimitException;
import com.cycrilabs.vuestra.accounting.core.earnings.control.EarningsDataProvider;
import com.cycrilabs.vuestra.accounting.core.eulerpool.control.EulerpoolException;
import com.cycrilabs.vuestra.accounting.core.eulerpool.control.EulerpoolGateway;
import com.cycrilabs.vuestra.accounting.core.eulerpool.control.EulerpoolIdentifiers;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

import io.quarkus.logging.Log;

/**
 * Earnings of the earnings calendar API of Eulerpool: the past and upcoming quarterly
 * announcements of a security with one request, each with date ({@code date}), time
 * ({@code hour}: {@code bmo}, {@code dmh} or {@code amc}, often empty), fiscal year and quarter
 * ({@code year}, {@code quarter}), reported and estimated EPS ({@code epsActual},
 * {@code epsEstimate}) and revenue ({@code revenueActual}, {@code revenueEstimate}, as number or
 * text). Eulerpool tells no currency, so the currency of the security is assumed, and no
 * surprise, which is derived from the EPS. Without an API key, the provider is not available.
 * <p>
 * Securities are looked up like their dividends, see {@link EulerpoolIdentifiers}: by ISIN, and
 * US listings by ticker if Eulerpool does not know their ISIN or answers it with an unreadable
 * response.
 */
@ApplicationScoped
public class EulerpoolEarningsDataProvider implements EarningsDataProvider {
    public static final String ID = "eulerpool";
    static final String RESOURCE = "equity-extended/earnings-calendar";
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final EulerpoolGateway gateway;
    private final Clock clock;

    @Inject
    public EulerpoolEarningsDataProvider(final EulerpoolGateway gateway) {
        this(gateway, Clock.systemDefaultZone());
    }

    EulerpoolEarningsDataProvider(final EulerpoolGateway gateway, final Clock clock) {
        this.gateway = gateway;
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
        final Optional<String> isin = EulerpoolIdentifiers.isin(identity);
        final Optional<String> ticker = EulerpoolIdentifiers.usTicker(identity);
        if (isin.isPresent()) {
            final Optional<JsonValue> response = read(isin.get());
            if (response.isPresent()
                && response.get().getValueType() == JsonValue.ValueType.ARRAY) {
                return toEvents(isin.get(), response.get().asJsonArray(), since, today());
            }
            if (ticker.isEmpty()) {
                if (response.isEmpty()) {
                    return List.of();
                }
                throw unreadable(isin.get());
            }
            Log.debugf("Eulerpool has no readable earnings of %s, reading %s", isin.get(),
                    ticker.get());
        } else if (ticker.isEmpty()) {
            Log.debugf("Eulerpool is not asked for the earnings of %s on %s without ISIN",
                    identity.ticker(), identity.exchangeOperatingMic());
            return List.of();
        }
        final Optional<JsonValue> response = read(ticker.get());
        if (response.isEmpty()) {
            return List.of();
        }
        if (response.get().getValueType() != JsonValue.ValueType.ARRAY) {
            throw unreadable(ticker.get());
        }
        return toEvents(ticker.get(), response.get().asJsonArray(), since, today());
    }

    /**
     * The events of a response announced on or after {@code since}. Earnings with a reported
     * EPS or announced before today are {@code REPORTED}, the others {@code UPCOMING}. Entries
     * without a valid date are skipped.
     */
    static List<EarningsEventDTO> toEvents(final String identifier, final JsonArray response,
            final LocalDate since, final LocalDate today) {
        final List<EarningsEventDTO> events = new ArrayList<>();
        for (final JsonValue value : response) {
            if (value.getValueType() != JsonValue.ValueType.OBJECT) {
                continue;
            }
            final JsonObject json = value.asJsonObject();
            final LocalDate date = date(json);
            if (date == null) {
                Log.warnf("Skipped the earnings %s of %s without valid date", json, identifier);
                continue;
            }
            if (date.isBefore(since)) {
                continue;
            }
            final EarningsEventDTO event = new EarningsEventDTO();
            event.setAnnouncementDate(date);
            event.setAnnouncementTiming(timing(json.get("hour")));
            final BigDecimal year = amount(json, "year");
            final BigDecimal quarter = amount(json, "quarter");
            event.setFiscalYear(year == null ? null : year.intValue());
            event.setFiscalQuarter(quarter == null || quarter.intValue() < 1
                                   || quarter.intValue() > 4 ? null : quarter.intValue());
            event.setEstimatedEps(amount(json, "epsEstimate"));
            event.setReportedEps(amount(json, "epsActual"));
            event.setEstimatedRevenue(amount(json, "revenueEstimate"));
            event.setReportedRevenue(amount(json, "revenueActual"));
            if (event.getEstimatedEps() != null && event.getReportedEps() != null) {
                event.setSurprise(event.getReportedEps().subtract(event.getEstimatedEps()));
                if (event.getEstimatedEps().signum() != 0) {
                    event.setSurprisePercent(event.getSurprise()
                            .multiply(HUNDRED)
                            .divide(event.getEstimatedEps().abs(), 4, RoundingMode.HALF_UP));
                }
            }
            event.setStatus(event.getReportedEps() != null || date.isBefore(today)
                            ? EarningsEventStatus.REPORTED
                            : EarningsEventStatus.UPCOMING);
            events.add(event);
        }
        return events;
    }

    static EarningsAnnouncementTiming timing(final JsonValue hour) {
        if (!(hour instanceof JsonString text)) {
            return EarningsAnnouncementTiming.UNKNOWN;
        }
        return switch (text.getString().trim()) {
            case "bmo" -> EarningsAnnouncementTiming.BEFORE_MARKET_OPEN;
            case "dmh" -> EarningsAnnouncementTiming.DURING_MARKET_HOURS;
            case "amc" -> EarningsAnnouncementTiming.AFTER_MARKET_CLOSE;
            default -> EarningsAnnouncementTiming.UNKNOWN;
        };
    }

    private Optional<JsonValue> read(final String identifier) {
        try {
            return gateway.get(RESOURCE, identifier);
        } catch (final EulerpoolException e) {
            if (e.isRateLimited()) {
                throw new EarningsRateLimitException(e.getMessage());
            }
            throw new EarningsDataUnavailableException(e.getMessage(), e);
        }
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private static EarningsDataUnavailableException unreadable(final String identifier) {
        return new EarningsDataUnavailableException("Eulerpool answered the earnings of "
                + identifier + " without a list of earnings");
    }

    /**
     * The date of an entry, given as date or as time stamp, e.g. {@code 2024-01-25} or
     * {@code 2024-01-25T00:00:00.000Z}.
     */
    private static LocalDate date(final JsonObject json) {
        if (!(json.get("date") instanceof JsonString text)) {
            return null;
        }
        final String value = text.getString().trim();
        try {
            return LocalDate.parse(value.length() > 10 ? value.substring(0, 10) : value);
        } catch (final DateTimeParseException e) {
            return null;
        }
    }

    /**
     * A number given as number or as text; {@code null} if missing or invalid.
     */
    private static BigDecimal amount(final JsonObject json, final String key) {
        final JsonValue value = json.get(key);
        if (value instanceof JsonNumber number) {
            return number.bigDecimalValue();
        }
        if (value instanceof JsonString text) {
            try {
                return new BigDecimal(text.getString().trim());
            } catch (final NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
