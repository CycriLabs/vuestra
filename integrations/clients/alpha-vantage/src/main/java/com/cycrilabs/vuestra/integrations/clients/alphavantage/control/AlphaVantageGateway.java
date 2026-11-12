package com.cycrilabs.vuestra.integrations.clients.alphavantage.control;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonValue;

/**
 * Calls the query endpoint of <a href="https://www.alphavantage.co/documentation/">Alpha
 * Vantage</a> with the configured API key. Alpha Vantage answers errors with status 200 and a
 * JSON object that only holds a message: {@code Error Message} for invalid requests, e.g. a
 * missing key, and {@code Information} or {@code Note} for an exhausted request quota or a
 * function that the key may not use.
 * <p>
 * A plain HTTP client is used instead of a REST client on purpose: the platform registers OIDC
 * filters for all REST clients, and the access tokens of the platform must not be sent to Alpha
 * Vantage. The URL contains the API key, so it is never logged or put into a message.
 */
@ApplicationScoped
public class AlphaVantageGateway {
    private static final String ERROR_MESSAGE = "Error Message";
    private static final String INFORMATION = "Information";
    private static final String NOTE = "Note";

    private final AlphaVantageConfig config;
    private final HttpClient http;

    public AlphaVantageGateway(final AlphaVantageConfig config) {
        this.config = config;
        this.http = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    /**
     * Whether an API key is configured.
     */
    public boolean isConfigured() {
        return apiKey().isPresent();
    }

    /**
     * Calls a function of Alpha Vantage for a symbol, e.g. {@code DIVIDENDS}.
     *
     * @throws AlphaVantageException if no API key is configured, Alpha Vantage cannot be
     *         reached, rejects the request or answers with an invalid response
     */
    public JsonObject query(final String function, final String symbol) {
        return parse(function, send(function + " of " + symbol, function,
                "&symbol=" + encode(symbol), "application/json"));
    }

    /**
     * Calls a function of Alpha Vantage that answers with CSV, e.g. {@code EARNINGS_CALENDAR},
     * with further query parameters.
     *
     * @return the CSV
     * @throws AlphaVantageException if no API key is configured, Alpha Vantage cannot be
     *         reached, rejects the request or answers with JSON instead of CSV
     */
    public String download(final String function, final Map<String, String> parameters) {
        final StringBuilder query = new StringBuilder();
        parameters.forEach((name, value) -> query.append('&')
                .append(encode(name))
                .append('=')
                .append(encode(value)));
        return parseCsv(function, send(function, function, query.toString(), "text/csv"));
    }

    /**
     * Sends a request and returns the body of the response.
     *
     * @param subject the requested data for messages, e.g. {@code DIVIDENDS of IBM}
     */
    private String send(final String subject, final String function, final String parameters,
            final String accept) {
        final String apiKey = apiKey().orElseThrow(
                () -> new AlphaVantageException("No Alpha Vantage API key is configured", false,
                        null));
        final HttpRequest request = HttpRequest.newBuilder(URI.create(config.url()
                        + "?function=" + encode(function) + parameters
                        + "&apikey=" + encode(apiKey)))
                .timeout(config.timeout())
                .header("Accept", accept)
                .GET()
                .build();
        final HttpResponse<String> response;
        try {
            response = http.send(request, BodyHandlers.ofString());
        } catch (final IOException e) {
            throw new AlphaVantageException("Alpha Vantage is not reachable", false, e);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AlphaVantageException("The request to Alpha Vantage was interrupted", false,
                    e);
        }
        if (response.statusCode() != 200) {
            throw new AlphaVantageException("Alpha Vantage answered " + subject
                    + " with status " + response.statusCode(), false, null);
        }
        return response.body();
    }

    /**
     * Parses a CSV response of Alpha Vantage, which answers errors with JSON.
     *
     * @throws AlphaVantageException if the response is JSON
     */
    public static String parseCsv(final String function, final String body) {
        if (body.stripLeading().startsWith("{")) {
            parse(function, body);
            throw new AlphaVantageException("Alpha Vantage answered " + function
                    + " with JSON instead of CSV", false, null);
        }
        return body;
    }

    /**
     * Parses a response of Alpha Vantage.
     *
     * @throws AlphaVantageException if the response is no JSON object or only holds an error
     *         message
     */
    public static JsonObject parse(final String function, final String body) {
        final JsonObject json;
        try (JsonReader reader = Json.createReader(new StringReader(body))) {
            json = reader.readObject();
        } catch (final JsonException | IllegalStateException e) {
            throw new AlphaVantageException("Alpha Vantage answered " + function
                    + " with an invalid response", false, e);
        }
        final Optional<String> error = message(json, ERROR_MESSAGE);
        if (error.isPresent()) {
            throw new AlphaVantageException("Alpha Vantage rejected " + function + ": "
                    + error.get(), false, null);
        }
        final Optional<String> information = message(json, INFORMATION)
                .or(() -> message(json, NOTE));
        if (information.isPresent()) {
            throw new AlphaVantageException("Alpha Vantage rejected " + function + ": "
                    + information.get(), isRateLimit(information.get()), null);
        }
        return json;
    }

    /**
     * Whether a message of Alpha Vantage tells that the request quota is exhausted, e.g. "Our
     * standard API rate limit is 25 requests per day" or "... call frequency is 5 calls per
     * minute".
     */
    static boolean isRateLimit(final String message) {
        final String text = message.toLowerCase(Locale.ROOT);
        return text.contains("rate limit") || text.contains("requests per")
                || text.contains("call frequency") || text.contains("calls per");
    }

    private static Optional<String> message(final JsonObject json, final String key) {
        final JsonValue value = json.get(key);
        return value != null && value.getValueType() == JsonValue.ValueType.STRING
               ? Optional.of(json.getString(key))
               : Optional.empty();
    }

    private Optional<String> apiKey() {
        return config.apiKey().map(String::trim).filter(key -> !key.isEmpty());
    }

    private static String encode(final String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
