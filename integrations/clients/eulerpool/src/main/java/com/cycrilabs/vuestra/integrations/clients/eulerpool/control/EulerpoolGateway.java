package com.cycrilabs.vuestra.integrations.clients.eulerpool.control;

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
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonValue;

/**
 * Calls the <a href="https://eulerpool.com/developers">Eulerpool API</a> with the configured API
 * key. Eulerpool answers an unknown security with status 404, an invalid key with 401, an
 * exhausted request quota with 429 and errors with a JSON object holding an {@code error}
 * message.
 * <p>
 * The key is passed as {@code token} query parameter: Eulerpool ignores an invalid key in the
 * {@code Authorization} header and answers anonymously instead, so a wrong key would go
 * unnoticed. A plain HTTP client is used instead of a REST client on purpose: the platform
 * registers OIDC filters for all REST clients, and the access tokens of the platform must not be
 * sent to Eulerpool. The URL contains the API key, so it is never logged or put into a message.
 */
@ApplicationScoped
public class EulerpoolGateway {
    private static final String ERROR = "error";

    private final EulerpoolConfig config;
    private final HttpClient http;

    public EulerpoolGateway(final EulerpoolConfig config) {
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
     * Reads a resource of a security, e.g. {@code equity/dividends} of an ISIN.
     *
     * @return the response; empty if Eulerpool does not know the security
     * @throws EulerpoolException if no API key is configured, Eulerpool cannot be reached,
     *         rejects the request or answers with an invalid response
     */
    public Optional<JsonValue> get(final String resource, final String identifier) {
        final String apiKey = apiKey().orElseThrow(
                () -> new EulerpoolException("No Eulerpool API key is configured", false, null));
        final HttpRequest request = HttpRequest.newBuilder(URI.create(config.url() + "/api/1/"
                        + resource + "/" + encode(identifier) + "?token=" + encode(apiKey)))
                .timeout(config.timeout())
                .header("Accept", "application/json")
                .GET()
                .build();
        final HttpResponse<String> response;
        try {
            response = http.send(request, BodyHandlers.ofString());
        } catch (final IOException e) {
            throw new EulerpoolException("Eulerpool is not reachable", false, e);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new EulerpoolException("The request to Eulerpool was interrupted", false, e);
        }
        return parse(resource, response.statusCode(), response.body());
    }

    /**
     * Parses a response of Eulerpool.
     *
     * @return the response; empty for status 404
     * @throws EulerpoolException if the status is not 200 or the body is no JSON
     */
    public static Optional<JsonValue> parse(final String resource, final int status,
            final String body) {
        if (status == 404) {
            return Optional.empty();
        }
        final Optional<JsonValue> json = read(body);
        if (status != 200) {
            final String reason = json.flatMap(EulerpoolGateway::error)
                    .orElse("status " + status);
            throw new EulerpoolException("Eulerpool rejected " + resource + ": " + reason,
                    status == 429, null);
        }
        return Optional.of(json.orElseThrow(() -> new EulerpoolException("Eulerpool answered "
                + resource + " with an invalid response", false, null)));
    }

    private static Optional<JsonValue> read(final String body) {
        try (JsonReader reader = Json.createReader(new StringReader(body))) {
            return Optional.of(reader.readValue());
        } catch (final JsonException | IllegalStateException e) {
            return Optional.empty();
        }
    }

    private static Optional<String> error(final JsonValue json) {
        if (json.getValueType() != JsonValue.ValueType.OBJECT) {
            return Optional.empty();
        }
        final JsonObject object = json.asJsonObject();
        final JsonValue error = object.get(ERROR);
        return error != null && error.getValueType() == JsonValue.ValueType.STRING
               ? Optional.of(object.getString(ERROR))
               : Optional.empty();
    }

    private Optional<String> apiKey() {
        return config.apiKey().map(String::trim).filter(key -> !key.isEmpty());
    }

    private static String encode(final String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
