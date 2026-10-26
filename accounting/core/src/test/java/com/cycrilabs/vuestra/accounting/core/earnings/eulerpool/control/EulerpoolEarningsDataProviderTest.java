package com.cycrilabs.vuestra.accounting.core.earnings.eulerpool.control;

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

import jakarta.json.Json;
import jakarta.json.JsonValue;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsAnnouncementTiming;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventStatus;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsRateLimitException;
import com.cycrilabs.vuestra.accounting.core.eulerpool.control.EulerpoolConfig;
import com.cycrilabs.vuestra.accounting.core.eulerpool.control.EulerpoolGateway;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

/**
 * Tests against responses recorded from Eulerpool in October 2026 ({@code earnings-allianz.json},
 * shortened) and shaped like them ({@code earnings-ibm.json}, with the time stamps of the API
 * documentation).
 */
class EulerpoolEarningsDataProviderTest {
    private static final LocalDate SINCE = LocalDate.of(2026, 1, 1);
    private static final String ALLIANZ_ISIN = "DE0008404005";
    private static final String IBM_ISIN = "US4592001014";
    private static final InstrumentIdentity ALLIANZ =
            new InstrumentIdentity("ALV", "XETR", ALLIANZ_ISIN);
    private static final InstrumentIdentity IBM = new InstrumentIdentity("ibm", "XNYS", IBM_ISIN);

    private final FakeGateway gateway = new FakeGateway();
    private final EulerpoolEarningsDataProvider provider = new EulerpoolEarningsDataProvider(
            gateway, Clock.fixed(Instant.parse("2026-10-26T10:00:00Z"), ZoneOffset.UTC));

    @Test
    void readsTheReportedAndUpcomingEarningsOfTheIsinSinceTheGivenDay() {
        gateway.answer(ALLIANZ_ISIN, 200, "earnings-allianz.json");

        final List<EarningsEventDTO> result = provider.earnings(ALLIANZ, SINCE);

        assertThat(gateway.requests)
                .containsExactly("equity-extended/earnings-calendar " + ALLIANZ_ISIN);
        assertThat(result)
                .extracting(EarningsEventDTO::getAnnouncementDate,
                        EarningsEventDTO::getFiscalYear, EarningsEventDTO::getFiscalQuarter,
                        EarningsEventDTO::getEstimatedEps, EarningsEventDTO::getReportedEps,
                        EarningsEventDTO::getEstimatedRevenue,
                        EarningsEventDTO::getReportedRevenue, EarningsEventDTO::getStatus)
                .containsExactly(
                        tuple(LocalDate.of(2026, 2, 26), 2025, 4, new BigDecimal("7.39"),
                                new BigDecimal("6.98"), new BigDecimal("41395000000"),
                                new BigDecimal("37858000000"), EarningsEventStatus.REPORTED),
                        tuple(LocalDate.of(2026, 5, 13), 2026, 1, new BigDecimal("6.92"),
                                new BigDecimal("9.71"), new BigDecimal("40502670000"),
                                new BigDecimal("31065000000"), EarningsEventStatus.REPORTED),
                        tuple(LocalDate.of(2026, 8, 7), 2026, 2, new BigDecimal("6.96"),
                                new BigDecimal("6.47"), new BigDecimal("20141370000"),
                                new BigDecimal("45078660000"), EarningsEventStatus.REPORTED),
                        tuple(LocalDate.of(2026, 11, 12), 2026, 3, new BigDecimal("8.71"), null,
                                new BigDecimal("39899410000"), null,
                                EarningsEventStatus.UPCOMING),
                        tuple(LocalDate.of(2027, 2, 24), 2026, 4, new BigDecimal("8.71"), null,
                                new BigDecimal("43390210000"), null,
                                EarningsEventStatus.UPCOMING));
        assertThat(result).extracting(EarningsEventDTO::getAnnouncementTiming)
                .containsOnly(EarningsAnnouncementTiming.UNKNOWN);
        assertThat(result).extracting(EarningsEventDTO::getFiscalPeriodEnd).containsOnlyNulls();
        assertThat(result).extracting(EarningsEventDTO::getCurrency).containsOnlyNulls();
    }

    @Test
    void derivesTheSurpriseFromTheEps() {
        gateway.answer(ALLIANZ_ISIN, 200, "earnings-allianz.json");

        assertThat(provider.earnings(ALLIANZ, SINCE))
                .extracting(EarningsEventDTO::getSurprise, EarningsEventDTO::getSurprisePercent)
                .startsWith(tuple(new BigDecimal("-0.41"), new BigDecimal("-5.5480")),
                        tuple(new BigDecimal("2.79"), new BigDecimal("40.3179")))
                .endsWith(tuple(null, null));
    }

    @Test
    void readsTimeStampsTextualRevenueAndTheTimeOfDay() {
        gateway.answer(IBM_ISIN, 200, "earnings-ibm.json");

        assertThat(provider.earnings(IBM, SINCE))
                .extracting(EarningsEventDTO::getAnnouncementDate,
                        EarningsEventDTO::getAnnouncementTiming,
                        EarningsEventDTO::getReportedRevenue)
                .containsExactly(
                        tuple(LocalDate.of(2026, 7, 22),
                                EarningsAnnouncementTiming.AFTER_MARKET_CLOSE,
                                new BigDecimal("16977000000")),
                        tuple(LocalDate.of(2026, 10, 21),
                                EarningsAnnouncementTiming.AFTER_MARKET_CLOSE,
                                new BigDecimal("17560000000")),
                        tuple(LocalDate.of(2027, 1, 27),
                                EarningsAnnouncementTiming.AFTER_MARKET_CLOSE, null));
    }

    @Test
    void mapsTheTimesOfDay() {
        assertThat(EulerpoolEarningsDataProvider.timing(Json.createValue("bmo")))
                .isEqualTo(EarningsAnnouncementTiming.BEFORE_MARKET_OPEN);
        assertThat(EulerpoolEarningsDataProvider.timing(Json.createValue("dmh")))
                .isEqualTo(EarningsAnnouncementTiming.DURING_MARKET_HOURS);
        assertThat(EulerpoolEarningsDataProvider.timing(Json.createValue("amc")))
                .isEqualTo(EarningsAnnouncementTiming.AFTER_MARKET_CLOSE);
        assertThat(EulerpoolEarningsDataProvider.timing(JsonValue.NULL))
                .isEqualTo(EarningsAnnouncementTiming.UNKNOWN);
        assertThat(EulerpoolEarningsDataProvider.timing(null))
                .isEqualTo(EarningsAnnouncementTiming.UNKNOWN);
    }

    @Test
    void fallsBackToTheTickerOfAUsListingIfTheIsinIsUnreadable() {
        gateway.answer(IBM_ISIN, 200, "encrypted.json");
        gateway.answer("IBM", 200, "earnings-ibm.json");

        assertThat(provider.earnings(IBM, SINCE)).hasSize(3);
        assertThat(gateway.requests).containsExactly(
                "equity-extended/earnings-calendar " + IBM_ISIN,
                "equity-extended/earnings-calendar IBM");
    }

    @Test
    void fallsBackToTheTickerOfAUsListingIfTheIsinIsUnknown() {
        gateway.answer("IBM", 200, "earnings-ibm.json");

        assertThat(provider.earnings(IBM, SINCE)).hasSize(3);
    }

    @Test
    void neverLooksUpOtherListingsByTicker() {
        assertThat(provider.earnings(new InstrumentIdentity("ALV", "XETR", null), SINCE))
                .isEmpty();
        assertThat(provider.earnings(ALLIANZ, SINCE)).isEmpty();
        assertThat(gateway.requests)
                .containsExactly("equity-extended/earnings-calendar " + ALLIANZ_ISIN);
    }

    @Test
    void reportsAnUnreadableResponseOfAnotherListingAsUnavailable() {
        gateway.answer(ALLIANZ_ISIN, 200, "encrypted.json");

        assertThatThrownBy(() -> provider.earnings(ALLIANZ, SINCE))
                .isExactlyInstanceOf(EarningsDataUnavailableException.class)
                .hasMessage("Eulerpool answered the earnings of DE0008404005 without a list of "
                        + "earnings");
    }

    @Test
    void reportsAnExhaustedQuotaAsRateLimit() {
        gateway.answer(ALLIANZ_ISIN, 429, "not-found.json");

        assertThatThrownBy(() -> provider.earnings(ALLIANZ, SINCE))
                .isInstanceOf(EarningsRateLimitException.class);
    }

    @Test
    void reportsAnInvalidApiKeyAsUnavailable() {
        gateway.answer(ALLIANZ_ISIN, 401, "invalid-api-key.json");

        assertThatThrownBy(() -> provider.earnings(ALLIANZ, SINCE))
                .isExactlyInstanceOf(EarningsDataUnavailableException.class)
                .hasMessageContaining("Invalid API key");
    }

    @Test
    void isOnlyAvailableWithAnApiKey() {
        assertThat(new EulerpoolEarningsDataProvider(new EulerpoolGateway(new FakeConfig(null)))
                .isAvailable()).isFalse();
        assertThat(provider.isAvailable()).isTrue();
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
            try (InputStream in = EulerpoolEarningsDataProviderTest.class
                    .getResourceAsStream("/eulerpool/" + name)) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }
}
