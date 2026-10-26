package com.cycrilabs.vuestra.accounting.core.dividends.eulerpool.control;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.TreeMap;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonArray;
import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendRateLimitException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendStatus;
import com.cycrilabs.vuestra.accounting.core.dividends.control.DividendDataProvider;
import com.cycrilabs.vuestra.accounting.core.eulerpool.control.EulerpoolException;
import com.cycrilabs.vuestra.accounting.core.eulerpool.control.EulerpoolGateway;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

import io.quarkus.logging.Log;

/**
 * Dividends of the dividends API of Eulerpool: the dividends of a security with ex date
 * ({@code period}), payment date ({@code payDate}) and amount per share ({@code dividend}).
 * Eulerpool tells no currency, so the currency of the security is assumed. Without an API key,
 * the provider is not available.
 * <p>
 * Securities are looked up by ISIN, as tickers are ambiguous across exchanges, e.g. {@code ALV}
 * is Autoliv and not Allianz. Only US listings fall back to their ticker, if they have no ISIN,
 * Eulerpool does not know their ISIN or answers it with an unreadable response (some ISINs, e.g.
 * the one of IBM, are answered with an encrypted object instead of the list, checked in October
 * 2026).
 * <p>
 * Eulerpool often leaves the payment date of the latest dividends empty. It is estimated from
 * the usual gap between ex and payment date of the security then, so the dividend falls into
 * the right month; a later synchronization takes over the actual date.
 */
@ApplicationScoped
public class EulerpoolDividendDataProvider implements DividendDataProvider {
    public static final String ID = "eulerpool";
    static final String RESOURCE = "equity/dividends";
    /**
     * Number of the latest dividends with ex and payment date whose gap is used to estimate a
     * missing payment date.
     */
    private static final int GAP_SAMPLES = 4;
    /**
     * Operating MICs of the US exchanges whose listings may be looked up by ticker.
     */
    private static final Set<String> US_EXCHANGES = Set.of("XNAS", "XNYS", "XASE", "ARCX",
            "BATS", "OTCM");

    private final EulerpoolGateway gateway;
    private final Clock clock;

    @Inject
    public EulerpoolDividendDataProvider(final EulerpoolGateway gateway) {
        this(gateway, Clock.systemDefaultZone());
    }

    EulerpoolDividendDataProvider(final EulerpoolGateway gateway, final Clock clock) {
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
    public List<DividendEventDTO> dividends(final InstrumentIdentity identity,
            final LocalDate since) {
        final Optional<String> isin = isin(identity);
        final Optional<String> ticker = usTicker(identity);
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
            Log.debugf("Eulerpool has no readable dividends of %s, reading %s", isin.get(),
                    ticker.get());
        } else if (ticker.isEmpty()) {
            Log.debugf("Eulerpool is not asked for the dividends of %s on %s without ISIN",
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

    static Optional<String> isin(final InstrumentIdentity identity) {
        return Optional.ofNullable(identity.isin())
                .map(isin -> isin.trim().toUpperCase(Locale.ROOT))
                .filter(isin -> !isin.isEmpty());
    }

    /**
     * The ticker of a US listing; empty for listings of other or unknown exchanges.
     */
    static Optional<String> usTicker(final InstrumentIdentity identity) {
        return Optional.ofNullable(identity.exchangeOperatingMic())
                .map(mic -> mic.toUpperCase(Locale.ROOT))
                .filter(US_EXCHANGES::contains)
                .map(mic -> identity.ticker().trim().toUpperCase(Locale.ROOT));
    }

    /**
     * The events of a response with an ex date on or after {@code since}, ordered by ex date.
     * Dividends with the same ex date, e.g. a regular and a special one, are added up. Missing
     * payment dates are {@link #usualGap estimated}. Events with a payment or ex date after
     * today are {@code ANNOUNCED}, the others {@code PAID}. Entries without a valid ex date or a
     * positive amount are skipped.
     */
    static List<DividendEventDTO> toEvents(final String identifier, final JsonArray response,
            final LocalDate since, final LocalDate today) {
        final TreeMap<LocalDate, Entry> entries = new TreeMap<>();
        for (final JsonValue value : response) {
            if (value.getValueType() != JsonValue.ValueType.OBJECT) {
                continue;
            }
            final JsonObject json = value.asJsonObject();
            final LocalDate exDate = date(json, "period");
            final BigDecimal amount = amount(json);
            if (exDate == null || amount == null || amount.signum() <= 0) {
                Log.warnf("Skipped the dividend %s of %s without valid ex date or amount", json,
                        identifier);
                continue;
            }
            entries.merge(exDate, new Entry(exDate, date(json, "payDate"), amount),
                    Entry::add);
        }
        final OptionalLong gap = usualGap(entries.values());
        final List<DividendEventDTO> events = new ArrayList<>();
        for (final Entry entry : entries.tailMap(since, true).values()) {
            final DividendEventDTO event = new DividendEventDTO();
            event.setExDate(entry.exDate());
            event.setPaymentDate(entry.paymentDate() != null || gap.isEmpty()
                                 ? entry.paymentDate()
                                 : entry.exDate().plusDays(gap.getAsLong()));
            event.setAmountPerShare(entry.amount());
            event.setStatus(entry.exDate().isAfter(today)
                            || event.expectedPaymentDate().isAfter(today)
                            ? DividendStatus.ANNOUNCED
                            : DividendStatus.PAID);
            events.add(event);
        }
        return events;
    }

    /**
     * The median number of days between ex and payment date of the latest dividends that have
     * both; empty if none has.
     */
    static OptionalLong usualGap(final Iterable<Entry> entries) {
        final List<Long> gaps = new ArrayList<>();
        for (final Entry entry : entries) {
            if (entry.paymentDate() != null && !entry.paymentDate().isBefore(entry.exDate())) {
                gaps.add(ChronoUnit.DAYS.between(entry.exDate(), entry.paymentDate()));
            }
        }
        if (gaps.isEmpty()) {
            return OptionalLong.empty();
        }
        final List<Long> latest = new ArrayList<>(
                gaps.subList(Math.max(0, gaps.size() - GAP_SAMPLES), gaps.size()));
        latest.sort(null);
        return OptionalLong.of(latest.get(latest.size() / 2));
    }

    private Optional<JsonValue> read(final String identifier) {
        try {
            return gateway.get(RESOURCE, identifier);
        } catch (final EulerpoolException e) {
            if (e.isRateLimited()) {
                throw new DividendRateLimitException(e.getMessage());
            }
            throw new DividendDataUnavailableException(e.getMessage(), e);
        }
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private static DividendDataUnavailableException unreadable(final String identifier) {
        return new DividendDataUnavailableException("Eulerpool answered the dividends of "
                + identifier + " without a list of dividends");
    }

    private static LocalDate date(final JsonObject json, final String key) {
        final JsonValue value = json.get(key);
        if (!(value instanceof JsonString text)) {
            return null;
        }
        try {
            return LocalDate.parse(text.getString().trim());
        } catch (final DateTimeParseException e) {
            return null;
        }
    }

    private static BigDecimal amount(final JsonObject json) {
        return json.get("dividend") instanceof JsonNumber number ? number.bigDecimalValue() : null;
    }

    /**
     * A dividend of the response.
     */
    record Entry(LocalDate exDate, LocalDate paymentDate, BigDecimal amount) {
        Entry add(final Entry other) {
            return new Entry(exDate, paymentDate != null ? paymentDate : other.paymentDate(),
                    amount.add(other.amount()));
        }
    }
}
