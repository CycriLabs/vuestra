package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.shared.entity.Money;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter;

/**
 * Derives the daily holdings of an investment account from its trades and the security prices.
 * The quantity of a security is the sum of its trades; its price is the latest known price on or
 * before the day, or the price of the latest trade if no price is known.
 */
public final class HoldingsCalculator {
    private HoldingsCalculator() {
    }

    /**
     * A trade of the account.
     *
     * @param qty bought (positive) or sold (negative) quantity
     * @param price price per unit in the currency of the security
     */
    public record TradeLine(LocalDate date, UUID securityId, String currency, BigDecimal qty,
                            BigDecimal price) {
    }

    /**
     * An open position at the end of a day; price and amount in the currency of the security.
     */
    public record HoldingLine(LocalDate date, UUID securityId, String currency, BigDecimal qty,
                              BigDecimal price, BigDecimal amount) {
    }

    /**
     * @param holdings the open positions per day
     * @param values the market value of all positions per day in the currency of the account
     */
    public record Result(List<HoldingLine> holdings, NavigableMap<LocalDate, BigDecimal> values) {
    }

    /**
     * @param trades the trades of the account in any order
     * @param prices the known prices per security in the currency of the security
     * @param converter the converter into the currency of the account
     * @param accountCurrency the currency of the account
     * @param endDate the last calculated day
     */
    public static Result calculate(final List<TradeLine> trades,
            final Map<UUID, NavigableMap<LocalDate, BigDecimal>> prices,
            final CurrencyConverter converter, final String accountCurrency,
            final LocalDate endDate) {
        final TreeMap<LocalDate, List<TradeLine>> byDate = new TreeMap<>();
        trades.forEach(trade -> byDate.computeIfAbsent(trade.date(), d -> new ArrayList<>())
                .add(trade));
        final List<HoldingLine> holdings = new ArrayList<>();
        final TreeMap<LocalDate, BigDecimal> values = new TreeMap<>();
        if (byDate.isEmpty()) {
            return new Result(holdings, values);
        }

        final Map<UUID, BigDecimal> quantities = new LinkedHashMap<>();
        final Map<UUID, String> currencies = new HashMap<>();
        final Map<UUID, BigDecimal> lastTradePrices = new HashMap<>();
        final LocalDate lastDay =
                byDate.lastKey().isAfter(endDate) ? byDate.lastKey() : endDate;
        for (LocalDate day = byDate.firstKey(); !day.isAfter(lastDay); day = day.plusDays(1)) {
            for (final TradeLine trade : byDate.getOrDefault(day, List.of())) {
                quantities.merge(trade.securityId(), trade.qty(), BigDecimal::add);
                currencies.put(trade.securityId(), trade.currency());
                lastTradePrices.put(trade.securityId(), trade.price());
            }

            BigDecimal value = BigDecimal.ZERO;
            for (final Map.Entry<UUID, BigDecimal> position : quantities.entrySet()) {
                if (position.getValue().signum() == 0) {
                    continue;
                }
                final UUID securityId = position.getKey();
                final BigDecimal price = priceAt(prices.get(securityId), day,
                        lastTradePrices.get(securityId));
                final BigDecimal amount = position.getValue().multiply(price)
                        .setScale(Money.SCALE, RoundingMode.HALF_EVEN);
                final String currency = currencies.get(securityId);
                holdings.add(new HoldingLine(day, securityId, currency, position.getValue(),
                        price, amount));
                value = value.add(converter.convert(amount, currency, accountCurrency, day));
            }
            values.put(day, value);
        }
        return new Result(holdings, values);
    }

    private static BigDecimal priceAt(final NavigableMap<LocalDate, BigDecimal> prices,
            final LocalDate day, final BigDecimal lastTradePrice) {
        if (prices == null) {
            return lastTradePrice;
        }
        final Map.Entry<LocalDate, BigDecimal> price = prices.floorEntry(day);
        return price == null ? lastTradePrice : price.getValue();
    }
}
