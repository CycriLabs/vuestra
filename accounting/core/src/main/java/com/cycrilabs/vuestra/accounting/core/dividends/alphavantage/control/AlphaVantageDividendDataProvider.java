package com.cycrilabs.vuestra.accounting.core.dividends.alphavantage.control;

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

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendRateLimitException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendStatus;
import com.cycrilabs.vuestra.accounting.core.alphavantage.control.AlphaVantageException;
import com.cycrilabs.vuestra.accounting.core.alphavantage.control.AlphaVantageGateway;
import com.cycrilabs.vuestra.accounting.core.alphavantage.control.AlphaVantageSymbols;
import com.cycrilabs.vuestra.accounting.core.dividends.control.DividendDataProvider;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

import io.quarkus.logging.Log;

/**
 * Dividends of the {@code DIVIDENDS} function of Alpha Vantage: the past and the declared
 * dividends of a symbol with ex, declaration, record and payment date and the amount per share.
 * Alpha Vantage tells no currency, so the currency of the security is assumed. Unknown dates are
 * returned as {@code "None"}. Without an API key, the provider is not available.
 * <p>
 * Alpha Vantage covers US listings, including the ADRs of foreign companies; for other listings,
 * e.g. on Xetra or in London, it answers with an empty list (checked in October 2026).
 */
@ApplicationScoped
public class AlphaVantageDividendDataProvider implements DividendDataProvider {
    public static final String ID = "alpha-vantage";
    static final String FUNCTION = "DIVIDENDS";
    private static final String NONE = "None";

    private final AlphaVantageGateway gateway;
    private final Clock clock;

    @Inject
    public AlphaVantageDividendDataProvider(final AlphaVantageGateway gateway) {
        this(gateway, Clock.systemDefaultZone());
    }

    AlphaVantageDividendDataProvider(final AlphaVantageGateway gateway, final Clock clock) {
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
        final Optional<String> symbol = AlphaVantageSymbols.symbol(identity);
        if (symbol.isEmpty()) {
            Log.debugf("Alpha Vantage has no dividends of %s on %s", identity.ticker(),
                    identity.exchangeOperatingMic());
            return List.of();
        }
        final JsonObject response;
        try {
            response = gateway.query(FUNCTION, symbol.get());
        } catch (final AlphaVantageException e) {
            if (e.isRateLimited()) {
                throw new DividendRateLimitException(e.getMessage());
            }
            throw new DividendDataUnavailableException(e.getMessage(), e);
        }
        return toEvents(symbol.get(), response, since, LocalDate.now(clock));
    }

    /**
     * The events of a response with an ex date on or after {@code since}. Events with a payment
     * or ex date after today are {@code ANNOUNCED}, the others {@code PAID}. Entries without a
     * valid ex date or a positive amount are skipped.
     *
     * @throws DividendDataUnavailableException if the response has no list of dividends
     */
    static List<DividendEventDTO> toEvents(final String symbol, final JsonObject response,
            final LocalDate since, final LocalDate today) {
        final JsonValue data = response.get("data");
        if (data == null || data.getValueType() != JsonValue.ValueType.ARRAY) {
            throw new DividendDataUnavailableException("Alpha Vantage answered " + FUNCTION
                    + " of " + symbol + " without a list of dividends");
        }
        final List<DividendEventDTO> events = new ArrayList<>();
        for (final JsonValue value : (JsonArray) data) {
            if (value.getValueType() != JsonValue.ValueType.OBJECT) {
                continue;
            }
            final JsonObject entry = value.asJsonObject();
            final LocalDate exDate = date(entry, "ex_dividend_date");
            final BigDecimal amount = amount(entry);
            if (exDate == null || amount == null || amount.signum() <= 0) {
                Log.warnf("Skipped the dividend %s of %s without valid ex date or amount",
                        entry, symbol);
                continue;
            }
            if (exDate.isBefore(since)) {
                continue;
            }
            final DividendEventDTO event = new DividendEventDTO();
            event.setExDate(exDate);
            event.setDeclarationDate(date(entry, "declaration_date"));
            event.setRecordDate(date(entry, "record_date"));
            event.setPaymentDate(date(entry, "payment_date"));
            event.setAmountPerShare(amount);
            event.setStatus(exDate.isAfter(today) || event.expectedPaymentDate().isAfter(today)
                            ? DividendStatus.ANNOUNCED
                            : DividendStatus.PAID);
            events.add(event);
        }
        return events;
    }

    private static LocalDate date(final JsonObject entry, final String key) {
        final String value = string(entry, key);
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (final DateTimeParseException e) {
            return null;
        }
    }

    private static BigDecimal amount(final JsonObject entry) {
        final String value = string(entry, "amount");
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
     * The text of a field; {@code null} if it is missing, blank or {@code "None"}.
     */
    private static String string(final JsonObject entry, final String key) {
        final JsonValue value = entry.get(key);
        if (value == null || value.getValueType() != JsonValue.ValueType.STRING) {
            return null;
        }
        final String text = entry.getString(key).trim();
        return text.isEmpty() || NONE.equals(text) ? null : text;
    }
}
