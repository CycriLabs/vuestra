package com.cycrilabs.vuestra.integrations.clients.eulerpool.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.util.Optional;

import jakarta.json.JsonValue;

import org.junit.jupiter.api.Test;

class EulerpoolGatewayTest {
    @Test
    void returnsTheBodyOfASuccessfulResponse() {
        assertThat(EulerpoolGateway.parse("equity/dividends", 200, "[]"))
                .get()
                .extracting(JsonValue::getValueType)
                .isEqualTo(JsonValue.ValueType.ARRAY);
    }

    @Test
    void answersAnUnknownSecurityWithNothing() {
        assertThat(EulerpoolGateway.parse("equity/dividends", 404,
                "{\"error\":\"Security not found\"}")).isEmpty();
    }

    @Test
    void reportsTheErrorOfARejectedRequest() {
        assertThatThrownBy(() -> EulerpoolGateway.parse("equity/dividends", 401,
                "{\"error\":\"Invalid API key.\"}"))
                .isInstanceOf(EulerpoolException.class)
                .hasMessage("Eulerpool rejected equity/dividends: Invalid API key.")
                .extracting(e -> ((EulerpoolException) e).isRateLimited())
                .isEqualTo(false);
    }

    @Test
    void reportsAnExhaustedQuotaAsRateLimited() {
        assertThatThrownBy(() -> EulerpoolGateway.parse("equity/dividends", 429, "Too many"))
                .isInstanceOf(EulerpoolException.class)
                .hasMessage("Eulerpool rejected equity/dividends: status 429")
                .extracting(e -> ((EulerpoolException) e).isRateLimited())
                .isEqualTo(true);
    }

    @Test
    void reportsAnInvalidBody() {
        assertThatThrownBy(() -> EulerpoolGateway.parse("equity/dividends", 200,
                "<html>Bad gateway</html>"))
                .isInstanceOf(EulerpoolException.class)
                .hasMessage("Eulerpool answered equity/dividends with an invalid response");
    }

    @Test
    void isOnlyConfiguredWithAnApiKey() {
        assertThat(new EulerpoolGateway(new Config(" ")).isConfigured()).isFalse();
        assertThat(new EulerpoolGateway(new Config(null)).isConfigured()).isFalse();
        assertThat(new EulerpoolGateway(new Config("key")).isConfigured()).isTrue();
    }

    private record Config(String key) implements EulerpoolConfig {
        @Override
        public String url() {
            return "http://localhost";
        }

        @Override
        public Optional<String> apiKey() {
            return Optional.ofNullable(key);
        }

        @Override
        public Duration timeout() {
            return Duration.ofSeconds(1);
        }
    }
}
