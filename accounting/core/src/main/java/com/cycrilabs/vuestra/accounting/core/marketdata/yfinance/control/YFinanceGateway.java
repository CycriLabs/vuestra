package com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.control;

import java.io.IOException;
import java.io.StringReader;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbException;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataRateLimitException;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinanceInfo;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinancePrice;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinanceQuote;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinanceSearchResult;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinanceSummary;

/**
 * Calls the Yahoo Finance API the way the yfinance library does
 * (https://github.com/ranaroussi/yfinance): the search is public, the quote summary requires a
 * session cookie and a crumb issued for it.
 * <p>
 * A plain HTTP client is used instead of a REST client on purpose: the platform registers OIDC
 * filters for all REST clients, and the access tokens of the platform must not be sent to Yahoo.
 */
@ApplicationScoped
public class YFinanceGateway {
    /**
     * Yahoo rejects requests without the user agent of a browser.
     */
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
            + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36";
    private static final String INFO_MODULES = String.join(",", "price", "summaryDetail",
            "defaultKeyStatistics", "financialData", "assetProfile");
    private static final String PRICE_MODULES = "price";
    private static final int UNAUTHORIZED = 401;
    private static final int NOT_FOUND = 404;
    private static final int TOO_MANY_REQUESTS = 429;

    private final YFinanceConfig config;
    private final HttpClient http;
    private final Jsonb jsonb = JsonbBuilder.create();
    private volatile String crumb;

    public YFinanceGateway(final YFinanceConfig config) {
        this.config = config;
        this.http = HttpClient.newBuilder()
                .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public List<YFinanceQuote> search(final String query, final int limit) {
        final HttpResponse<String> response = get(config.apiUrl() + "/v1/finance/search?q="
                + encode(query) + "&quotesCount=" + limit + "&newsCount=0&listsCount=0");
        requireOk(response, "search");
        try {
            return jsonb.fromJson(response.body(), YFinanceSearchResult.class)
                    .getQuotes()
                    .stream()
                    .filter(quote -> !Boolean.FALSE.equals(quote.getIsYahooFinance()))
                    .toList();
        } catch (final JsonbException e) {
            throw unavailable("returned an invalid search result", e);
        }
    }

    /**
     * Reads the key figures of a symbol; empty if Yahoo Finance does not know it.
     */
    public Optional<YFinanceInfo> info(final String symbol) {
        return quoteSummary(symbol, INFO_MODULES, body -> QuoteSummary.toInfo(symbol, body));
    }

    /**
     * Reads the current price of a symbol; empty if Yahoo Finance does not know it.
     */
    public Optional<YFinancePrice> price(final String symbol) {
        return quoteSummary(symbol, PRICE_MODULES, body -> QuoteSummary.toPrice(symbol, body));
    }

    /**
     * Reads the key figures and the current price of a symbol with a single request; empty if
     * Yahoo Finance does not know it.
     */
    public Optional<YFinanceSummary> summary(final String symbol) {
        return quoteSummary(symbol, INFO_MODULES, body -> QuoteSummary.toSummary(symbol, body));
    }

    private <T> Optional<T> quoteSummary(final String symbol, final String modules,
            final Function<JsonObject, Optional<T>> parser) {
        HttpResponse<String> response = quoteSummaryRequest(symbol, modules);
        if (response.statusCode() == UNAUTHORIZED) {
            // the crumb expired with the session cookie
            crumb = null;
            response = quoteSummaryRequest(symbol, modules);
        }
        if (response.statusCode() == NOT_FOUND) {
            return Optional.empty();
        }
        requireOk(response, "lookup of " + symbol);
        try (JsonReader reader = Json.createReader(new StringReader(response.body()))) {
            return parser.apply(reader.readObject());
        } catch (final JsonException | ClassCastException e) {
            throw unavailable("returned an invalid quote summary", e);
        }
    }

    private HttpResponse<String> quoteSummaryRequest(final String symbol, final String modules) {
        return get(config.apiUrl() + "/v10/finance/quoteSummary/" + encode(symbol) + "?modules="
                + modules + "&crumb=" + encode(crumb()));
    }

    private synchronized String crumb() {
        if (crumb == null) {
            // the response is a 404, but it sets the session cookie
            get(config.cookieUrl());
            final HttpResponse<String> response = get(config.apiUrl() + "/v1/test/getcrumb");
            requireOk(response, "crumb request");
            if (response.body().isBlank() || response.body().contains("<")) {
                throw unavailable("issued no crumb", null);
            }
            crumb = response.body().trim();
        }
        return crumb;
    }

    private HttpResponse<String> get(final String url) {
        final HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(config.timeout())
                .header("User-Agent", USER_AGENT)
                // the crumb is plain text and is refused for an Accept of JSON
                .header("Accept", "*/*")
                .GET()
                .build();
        try {
            return http.send(request, BodyHandlers.ofString());
        } catch (final IOException e) {
            throw unavailable("is not reachable", e);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable("request was interrupted", e);
        }
    }

    private static void requireOk(final HttpResponse<String> response, final String action) {
        if (response.statusCode() == TOO_MANY_REQUESTS) {
            throw new MarketDataRateLimitException(
                    "Yahoo Finance rejected the " + action + " because of too many requests");
        }
        if (response.statusCode() != 200) {
            throw unavailable(action + " failed with status " + response.statusCode(), null);
        }
    }

    private static String encode(final String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static MarketDataUnavailableException unavailable(final String reason,
            final Throwable cause) {
        return new MarketDataUnavailableException("Yahoo Finance " + reason, cause);
    }
}
