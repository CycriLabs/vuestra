package com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.control;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;

import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinanceInfo;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinancePrice;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinanceSummary;

/**
 * Flattens the quote summary of Yahoo Finance, like yfinance does for {@code Ticker.info}. The
 * summary is split into modules, and numbers are objects like
 * {@code {"raw": 28.93, "fmt": "28.93"}}, or {@code {}} if unknown.
 */
final class QuoteSummary {
    private QuoteSummary() {
    }

    /**
     * The figures of the summary; empty if it has no result.
     */
    static Optional<YFinanceInfo> toInfo(final String symbol, final JsonObject body) {
        return result(body).map(result -> flatten(symbol, result));
    }

    /**
     * The current price of the summary; empty if it has no result.
     */
    static Optional<YFinancePrice> toPrice(final String symbol, final JsonObject body) {
        return result(body).map(result -> price(symbol, result));
    }

    /**
     * The figures and the current price of the summary; empty if it has no result.
     */
    static Optional<YFinanceSummary> toSummary(final String symbol, final JsonObject body) {
        return result(body).map(result -> new YFinanceSummary(flatten(symbol, result),
                price(symbol, result)));
    }

    private static Optional<JsonObject> result(final JsonObject body) {
        final JsonObject summary = body.getJsonObject("quoteSummary");
        if (summary == null || summary.isNull("result")
                || summary.getJsonArray("result").isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(summary.getJsonArray("result").getJsonObject(0));
    }

    private static YFinancePrice price(final String symbol, final JsonObject result) {
        final JsonObject price = module(result, "price");
        final YFinancePrice quote = new YFinancePrice();
        quote.setSymbol(symbol);
        quote.setExchange(text(price, "exchange"));
        quote.setCurrency(text(price, "currency"));
        quote.setRegularMarketPrice(number(price, "regularMarketPrice"));
        // seconds since the epoch
        final BigDecimal time = number(price, "regularMarketTime");
        quote.setRegularMarketTime(time == null ? null
                : Instant.ofEpochSecond(time.longValue()));
        return quote;
    }

    private static YFinanceInfo flatten(final String symbol, final JsonObject result) {
        final JsonObject price = module(result, "price");
        final JsonObject detail = module(result, "summaryDetail");
        final JsonObject statistics = module(result, "defaultKeyStatistics");
        final JsonObject financial = module(result, "financialData");
        final JsonObject profile = module(result, "assetProfile");

        final YFinanceInfo info = new YFinanceInfo();
        info.setSymbol(symbol);
        info.setShortName(text(price, "shortName"));
        info.setLongName(text(price, "longName"));
        info.setQuoteType(text(price, "quoteType"));
        info.setExchange(text(price, "exchange"));
        info.setExchangeName(text(price, "exchangeName"));
        info.setCurrency(firstNonNull(text(price, "currency"), text(detail, "currency")));
        info.setCountry(text(profile, "country"));
        info.setSector(text(profile, "sector"));
        info.setIndustry(text(profile, "industry"));
        info.setCurrentPrice(number(financial, "currentPrice"));
        info.setRegularMarketPrice(number(price, "regularMarketPrice"));
        info.setMarketCap(firstNonNull(number(price, "marketCap"), number(detail, "marketCap")));
        info.setTrailingPE(number(detail, "trailingPE"));
        info.setForwardPE(firstNonNull(number(detail, "forwardPE"),
                number(statistics, "forwardPE")));
        info.setPriceToSalesTrailing12Months(number(detail, "priceToSalesTrailing12Months"));
        info.setPriceToBook(number(statistics, "priceToBook"));
        info.setPegRatio(number(statistics, "pegRatio"));
        info.setEnterpriseToEbitda(number(statistics, "enterpriseToEbitda"));
        info.setDividendYield(number(detail, "dividendYield"));
        info.setTrailingEps(number(statistics, "trailingEps"));
        info.setBeta(firstNonNull(number(detail, "beta"), number(statistics, "beta")));
        info.setFiftyTwoWeekHigh(number(detail, "fiftyTwoWeekHigh"));
        info.setFiftyTwoWeekLow(number(detail, "fiftyTwoWeekLow"));
        info.setProfitMargins(firstNonNull(number(financial, "profitMargins"),
                number(statistics, "profitMargins")));
        info.setReturnOnEquity(number(financial, "returnOnEquity"));
        return info;
    }

    private static JsonObject module(final JsonObject result, final String name) {
        final JsonValue module = result.get(name);
        return module instanceof final JsonObject object ? object : JsonValue.EMPTY_JSON_OBJECT;
    }

    private static String text(final JsonObject module, final String field) {
        return module.get(field) instanceof final JsonString text && !text.getString().isBlank()
                ? text.getString().trim()
                : null;
    }

    private static BigDecimal number(final JsonObject module, final String field) {
        final JsonValue value = module.get(field) instanceof final JsonObject object
                ? object.get("raw")
                : module.get(field);
        return value instanceof final JsonNumber number ? number.bigDecimalValue() : null;
    }

    private static <T> T firstNonNull(final T first, final T second) {
        return first != null ? first : second;
    }
}
