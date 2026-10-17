package com.cycrilabs.vuestra.accounting.core.exchangerates.frankfurter.control;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbException;

import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateProviderException;
import com.cycrilabs.vuestra.accounting.core.exchangerates.frankfurter.entity.FrankfurterLatestRates;
import com.cycrilabs.vuestra.accounting.core.exchangerates.frankfurter.entity.FrankfurterTimeSeries;

/**
 * Calls the time series endpoint of the Frankfurter API (https://frankfurter.dev).
 * <p>
 * A plain HTTP client is used instead of a REST client on purpose: the platform registers OIDC
 * filters for all REST clients, and the access tokens of the platform must not be sent to the
 * exchange-rate server.
 */
@ApplicationScoped
public class FrankfurterGateway {
    private static final int NOT_FOUND = 404;

    private final FrankfurterConfig config;
    private final HttpClient http;
    private final Jsonb jsonb = JsonbBuilder.create();

    public FrankfurterGateway(final FrankfurterConfig config) {
        this.config = config;
        this.http = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    /**
     * Reads the rates of the currencies from the start to the end date; empty if Frankfurter has
     * no rates for them because the range starts after its latest published day or it does not
     * know the currencies. For a range of only weekends or holidays, it returns the rates of the
     * last day before.
     *
     * @throws ExchangeRateProviderException if Frankfurter cannot be reached or answers with an
     *         error or an invalid time series
     */
    public Optional<FrankfurterTimeSeries> timeSeries(final String baseCurrency,
            final Set<String> currencies, final LocalDate startDate, final LocalDate endDate) {
        final String url = config.url() + "/" + startDate + ".." + endDate + "?base="
                + encode(baseCurrency) + "&symbols=" + encode(String.join(",", currencies));
        final HttpResponse<String> response = get(url);
        if (response.statusCode() == NOT_FOUND) {
            return Optional.empty();
        }
        if (response.statusCode() != 200) {
            throw unavailable("answered with status " + response.statusCode(), null);
        }
        try {
            return Optional.of(jsonb.fromJson(response.body(), FrankfurterTimeSeries.class));
        } catch (final JsonbException e) {
            throw unavailable("returned an invalid time series", e);
        }
    }

    /**
     * Reads the latest published rates of the currencies; empty if Frankfurter knows neither the
     * base currency nor any of the currencies.
     *
     * @throws ExchangeRateProviderException if Frankfurter cannot be reached or answers with an
     *         error or invalid rates
     */
    public Optional<FrankfurterLatestRates> latestRates(final String baseCurrency,
            final Set<String> currencies) {
        final String url = config.url() + "/latest?base=" + encode(baseCurrency) + "&symbols="
                + encode(String.join(",", currencies));
        final HttpResponse<String> response = get(url);
        if (response.statusCode() == NOT_FOUND) {
            return Optional.empty();
        }
        if (response.statusCode() != 200) {
            throw unavailable("answered with status " + response.statusCode(), null);
        }
        try {
            return Optional.of(jsonb.fromJson(response.body(), FrankfurterLatestRates.class));
        } catch (final JsonbException e) {
            throw unavailable("returned invalid latest rates", e);
        }
    }

    private HttpResponse<String> get(final String url) {
        final HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(config.timeout())
                .header("Accept", "application/json")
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

    private static String encode(final String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private ExchangeRateProviderException unavailable(final String reason,
            final Throwable cause) {
        return new ExchangeRateProviderException(
                "The exchange-rate server " + config.url() + " " + reason, cause);
    }
}
