package com.cycrilabs.vuestra.accounting.core.dividends.eulerpool.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import jakarta.json.JsonArray;
import jakarta.json.JsonValue;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendRateLimitException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendStatus;
import com.cycrilabs.vuestra.accounting.core.eulerpool.control.EulerpoolConfig;
import com.cycrilabs.vuestra.accounting.core.eulerpool.control.EulerpoolGateway;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

/**
 * Tests against responses recorded from Eulerpool in October 2026.
 */
class EulerpoolDividendDataProviderTest {
    private static final LocalDate SINCE = LocalDate.of(2023, 1, 1);
    private static final String ALLIANZ_ISIN = "DE0008404005";
    private static final String IBM_ISIN = "US4592001014";
    private static final InstrumentIdentity ALLIANZ =
            new InstrumentIdentity("ALV", "XETR", ALLIANZ_ISIN);
    private static final InstrumentIdentity IBM = new InstrumentIdentity("ibm", "XNYS", IBM_ISIN);

    private final FakeGateway gateway = new FakeGateway();
    private final EulerpoolDividendDataProvider provider = new EulerpoolDividendDataProvider(
            gateway, Clock.fixed(Instant.parse("2026-10-25T10:00:00Z"), ZoneOffset.UTC));

    @Test
    void readsTheDividendsOfTheIsinSinceTheGivenDay() {
        gateway.answer(ALLIANZ_ISIN, 200, "dividends-allianz.json");

        final List<DividendEventDTO> result = provider.dividends(ALLIANZ, SINCE);

        assertThat(gateway.requests).containsExactly("equity/dividends " + ALLIANZ_ISIN);
        assertThat(result)
                .extracting(DividendEventDTO::getExDate, DividendEventDTO::getPaymentDate,
                        DividendEventDTO::getAmountPerShare, DividendEventDTO::getStatus)
                .containsExactly(
                        tuple(LocalDate.of(2023, 5, 5), LocalDate.of(2023, 5, 9),
                                new BigDecimal("11.4"), DividendStatus.PAID),
                        tuple(LocalDate.of(2024, 5, 9), LocalDate.of(2024, 5, 13),
                                new BigDecimal("13.8"), DividendStatus.PAID),
                        tuple(LocalDate.of(2025, 5, 9), LocalDate.of(2025, 5, 13),
                                new BigDecimal("15.4"), DividendStatus.PAID),
                        tuple(LocalDate.of(2026, 5, 8), LocalDate.of(2026, 5, 12),
                                new BigDecimal("17.1"), DividendStatus.PAID));
        assertThat(result).extracting(DividendEventDTO::getDeclarationDate,
                DividendEventDTO::getRecordDate, DividendEventDTO::getCurrency,
                DividendEventDTO::getSecurityId).containsOnly(tuple(null, null, null, null));
    }

    @Test
    void estimatesMissingPaymentDatesFromTheUsualGap() {
        gateway.answer("IBM", 200, "dividends-ibm.json");

        final List<DividendEventDTO> result = provider.dividends(
                new InstrumentIdentity("IBM", "XNYS", null), LocalDate.of(2026, 1, 1));

        // the median of the latest gaps of 32, 33, 30 and 28 days
        assertThat(result)
                .extracting(DividendEventDTO::getExDate, DividendEventDTO::getPaymentDate)
                .containsExactly(
                        tuple(LocalDate.of(2026, 2, 10), LocalDate.of(2026, 3, 10)),
                        tuple(LocalDate.of(2026, 5, 8), LocalDate.of(2026, 6, 9)),
                        tuple(LocalDate.of(2026, 8, 10), LocalDate.of(2026, 9, 11)));
    }

    @Test
    void readsDeclaredDividendsAsAnnounced() {
        gateway.answer("US5949181045", 200, "dividends-microsoft.json");

        final List<DividendEventDTO> result = provider.dividends(
                new InstrumentIdentity("MSFT", "XNAS", "US5949181045"),
                LocalDate.of(2026, 8, 1));

        assertThat(result)
                .extracting(DividendEventDTO::getExDate, DividendEventDTO::getPaymentDate,
                        DividendEventDTO::getAmountPerShare, DividendEventDTO::getStatus)
                .containsExactly(
                        tuple(LocalDate.of(2026, 8, 20), LocalDate.of(2026, 9, 10),
                                new BigDecimal("0.91"), DividendStatus.PAID),
                        tuple(LocalDate.of(2026, 11, 19), LocalDate.of(2026, 12, 10),
                                new BigDecimal("0.98"), DividendStatus.ANNOUNCED));
    }

    @Test
    void leavesThePaymentDateEmptyWithoutAnyKnownGap() {
        final List<DividendEventDTO> result = EulerpoolDividendDataProvider.toEvents("X",
                array("""
                        [{"payDate": null, "period": "2026-05-08", "dividend": 1}]"""),
                SINCE, LocalDate.of(2026, 10, 25));

        assertThat(result).singleElement()
                .extracting(DividendEventDTO::getPaymentDate, DividendEventDTO::getStatus)
                .containsExactly(null, DividendStatus.PAID);
    }

    @Test
    void treatsADividendWithPassedExDateButFuturePaymentAsAnnounced() {
        final List<DividendEventDTO> result = EulerpoolDividendDataProvider.toEvents("IBM",
                array(gateway.read("dividends-ibm.json")), SINCE, LocalDate.of(2026, 8, 20));

        assertThat(result).last()
                .extracting(DividendEventDTO::getExDate, DividendEventDTO::getStatus)
                .containsExactly(LocalDate.of(2026, 8, 10), DividendStatus.ANNOUNCED);
    }

    @Test
    void addsUpDividendsWithTheSameExDate() {
        final List<DividendEventDTO> result = EulerpoolDividendDataProvider.toEvents("X",
                array("""
                        [{"payDate": "2026-05-12", "period": "2026-05-08", "dividend": 1.5},
                         {"payDate": null, "period": "2026-05-08", "dividend": 0.25}]"""),
                SINCE, LocalDate.of(2026, 10, 25));

        assertThat(result).singleElement()
                .extracting(DividendEventDTO::getPaymentDate,
                        DividendEventDTO::getAmountPerShare)
                .containsExactly(LocalDate.of(2026, 5, 12), new BigDecimal("1.75"));
    }

    @Test
    void skipsEntriesWithoutValidExDateOrAmount() {
        final List<DividendEventDTO> result = EulerpoolDividendDataProvider.toEvents("X",
                array("""
                        [{"payDate": "2026-02-12", "period": null, "dividend": 1},
                         {"payDate": "2026-03-12", "period": "2026-03-09", "dividend": null},
                         {"payDate": "2026-04-12", "period": "2026-04-09", "dividend": 0},
                         {"payDate": "2026-05-12", "period": "invalid", "dividend": 1},
                         "invalid",
                         {"payDate": "2026-06-12", "period": "2026-06-09", "dividend": 1}]"""),
                SINCE, LocalDate.of(2026, 10, 25));

        assertThat(result).extracting(DividendEventDTO::getExDate)
                .containsExactly(LocalDate.of(2026, 6, 9));
    }

    @Test
    void answersAnUnknownIsinWithoutDividends() {
        gateway.answer(ALLIANZ_ISIN, 404, "not-found.json");

        assertThat(provider.dividends(ALLIANZ, SINCE)).isEmpty();
        assertThat(gateway.requests).containsExactly("equity/dividends " + ALLIANZ_ISIN);
    }

    @Test
    void readsAUsListingByTickerIfItsIsinIsAnsweredUnreadably() {
        gateway.answer(IBM_ISIN, 200, "encrypted.json");
        gateway.answer("IBM", 200, "dividends-ibm.json");

        assertThat(provider.dividends(IBM, SINCE)).isNotEmpty();
        assertThat(gateway.requests).containsExactly("equity/dividends " + IBM_ISIN,
                "equity/dividends IBM");
    }

    @Test
    void readsAUsListingByTickerIfItsIsinIsUnknown() {
        gateway.answer(IBM_ISIN, 404, "not-found.json");
        gateway.answer("IBM", 200, "dividends-ibm.json");

        assertThat(provider.dividends(IBM, SINCE)).isNotEmpty();
        assertThat(gateway.requests).containsExactly("equity/dividends " + IBM_ISIN,
                "equity/dividends IBM");
    }

    @Test
    void reportsAnUnreadableResponseOfAForeignListingAsUnavailable() {
        gateway.answer(ALLIANZ_ISIN, 200, "encrypted.json");

        assertThatThrownBy(() -> provider.dividends(ALLIANZ, SINCE))
                .isExactlyInstanceOf(DividendDataUnavailableException.class)
                .hasMessage("Eulerpool answered the dividends of DE0008404005 without a list of "
                        + "dividends");
    }

    @Test
    void neverLooksUpAForeignListingByTicker() {
        assertThat(provider.dividends(new InstrumentIdentity("ALV", "XETR", " "), SINCE))
                .isEmpty();
        assertThat(provider.dividends(new InstrumentIdentity("ALV", null, null), SINCE))
                .isEmpty();
        assertThat(gateway.requests).isEmpty();
    }

    @Test
    void reportsAnExhaustedQuotaAsRateLimit() {
        gateway.answer(ALLIANZ_ISIN, 429, null);

        assertThatThrownBy(() -> provider.dividends(ALLIANZ, SINCE))
                .isInstanceOf(DividendRateLimitException.class);
    }

    @Test
    void reportsAnInvalidApiKeyAsUnavailable() {
        gateway.answer(ALLIANZ_ISIN, 401, "invalid-api-key.json");

        assertThatThrownBy(() -> provider.dividends(ALLIANZ, SINCE))
                .isExactlyInstanceOf(DividendDataUnavailableException.class)
                .hasMessageContaining("Invalid API key");
    }

    @Test
    void isOnlyAvailableWithAnApiKey() {
        assertThat(new EulerpoolDividendDataProvider(new EulerpoolGateway(new FakeConfig(" ")),
                Clock.systemUTC()).isAvailable()).isFalse();
        assertThat(provider.isAvailable()).isTrue();
    }

    private static JsonArray array(final String json) {
        return EulerpoolGateway.parse("test", 200, json).orElseThrow().asJsonArray();
    }

    private static final class FakeConfig implements EulerpoolConfig {
        private final String apiKey;

        private FakeConfig(final String apiKey) {
            this.apiKey = apiKey;
        }

        @Override
        public String url() {
            return "http://localhost";
        }

        @Override
        public Optional<String> apiKey() {
            return Optional.ofNullable(apiKey);
        }

        @Override
        public Duration timeout() {
            return Duration.ofSeconds(1);
        }
    }

    /**
     * Answers with recorded responses by identifier, parsed like Eulerpool's answers.
     */
    private static final class FakeGateway extends EulerpoolGateway {
        private final List<String> requests = new ArrayList<>();
        private final Map<String, Integer> statuses = new HashMap<>();
        private final Map<String, String> responses = new HashMap<>();

        private FakeGateway() {
            super(new FakeConfig("key"));
        }

        private void answer(final String identifier, final int status, final String response) {
            statuses.put(identifier, status);
            responses.put(identifier, response);
        }

        @Override
        public Optional<JsonValue> get(final String resource, final String identifier) {
            requests.add(resource + " " + identifier);
            final String response = responses.get(identifier);
            return EulerpoolGateway.parse(resource, statuses.getOrDefault(identifier, 404),
                    response == null ? "" : read(response));
        }

        private String read(final String name) {
            try (InputStream in = EulerpoolDividendDataProviderTest.class
                    .getResourceAsStream("/eulerpool/" + name)) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }
}
