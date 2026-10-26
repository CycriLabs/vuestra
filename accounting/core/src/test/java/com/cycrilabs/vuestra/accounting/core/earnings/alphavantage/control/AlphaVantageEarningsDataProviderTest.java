package com.cycrilabs.vuestra.accounting.core.earnings.alphavantage.control;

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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.json.JsonObject;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsAnnouncementTiming;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventStatus;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsRateLimitException;
import com.cycrilabs.vuestra.accounting.core.alphavantage.control.AlphaVantageConfig;
import com.cycrilabs.vuestra.accounting.core.alphavantage.control.AlphaVantageGateway;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

/**
 * Tests against responses recorded from Alpha Vantage in October 2026.
 */
class AlphaVantageEarningsDataProviderTest {
    private static final LocalDate SINCE = LocalDate.of(2026, 1, 1);
    private static final InstrumentIdentity IBM = new InstrumentIdentity("ibm", "XNYS", null);

    private static final InstrumentIdentity MSFT = new InstrumentIdentity("MSFT", "XNAS", null);
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-10-26T10:00:00Z"),
            ZoneOffset.UTC);

    private final FakeGateway gateway = new FakeGateway();
    private final AlphaVantageEarningsCalendar calendar = new AlphaVantageEarningsCalendar(
            gateway, new FakeEarningsConfig(), CLOCK);
    private final AlphaVantageEarningsDataProvider provider =
            new AlphaVantageEarningsDataProvider(gateway, calendar, CLOCK);

    @Test
    void readsTheQuarterlyEarningsAnnouncedSinceTheGivenDay() {
        gateway.response = "earnings-ibm.json";

        final List<EarningsEventDTO> result = provider.earnings(IBM, SINCE);

        assertThat(gateway.requests).containsExactly("EARNINGS IBM",
                "EARNINGS_CALENDAR horizon=3month");
        assertThat(result)
                .extracting(EarningsEventDTO::getFiscalPeriodEnd,
                        EarningsEventDTO::getAnnouncementDate,
                        EarningsEventDTO::getAnnouncementTiming,
                        EarningsEventDTO::getEstimatedEps, EarningsEventDTO::getReportedEps,
                        EarningsEventDTO::getSurprise, EarningsEventDTO::getSurprisePercent,
                        EarningsEventDTO::getStatus)
                .containsExactly(
                        tuple(LocalDate.of(2026, 9, 30), LocalDate.of(2026, 10, 21),
                                EarningsAnnouncementTiming.AFTER_MARKET_CLOSE,
                                new BigDecimal("2.88"), new BigDecimal("2.95"),
                                new BigDecimal("0.07"), new BigDecimal("2.4306"),
                                EarningsEventStatus.REPORTED),
                        tuple(LocalDate.of(2026, 6, 30), LocalDate.of(2026, 7, 22),
                                EarningsAnnouncementTiming.AFTER_MARKET_CLOSE,
                                new BigDecimal("2.93"), new BigDecimal("2.93"),
                                new BigDecimal("0"), new BigDecimal("0"),
                                EarningsEventStatus.REPORTED),
                        tuple(LocalDate.of(2026, 3, 31), LocalDate.of(2026, 4, 22),
                                EarningsAnnouncementTiming.AFTER_MARKET_CLOSE,
                                new BigDecimal("1.81"), new BigDecimal("1.91"),
                                new BigDecimal("0.1"), new BigDecimal("5.5249"),
                                EarningsEventStatus.REPORTED),
                        tuple(LocalDate.of(2025, 12, 31), LocalDate.of(2026, 1, 28),
                                EarningsAnnouncementTiming.AFTER_MARKET_CLOSE,
                                new BigDecimal("4.29"), new BigDecimal("4.52"),
                                new BigDecimal("0.23"), new BigDecimal("5.3613"),
                                EarningsEventStatus.REPORTED));
        assertThat(result).extracting(EarningsEventDTO::getCurrency).containsOnlyNulls();
        assertThat(result).extracting(EarningsEventDTO::getFiscalQuarter).containsOnlyNulls();
        assertThat(result).extracting(EarningsEventDTO::getSecurityId).containsOnlyNulls();
    }

    @Test
    void mapsNoneToUnknownValuesAndAnnouncementsFromTodayOnToUpcoming() {
        gateway.body = """
                {"symbol": "IBM", "quarterlyEarnings": [
                    {"fiscalDateEnding": "2026-12-31", "reportedDate": "2026-10-26",
                        "reportedEPS": "None", "estimatedEPS": "4.31", "surprise": "None",
                        "surprisePercentage": "None", "reportTime": "pre-market"},
                    {"fiscalDateEnding": "2026-09-30", "reportedDate": "2026-10-25",
                        "reportedEPS": "None", "estimatedEPS": "None", "surprise": "None",
                        "surprisePercentage": "None", "reportTime": ""}
                ]}""";

        assertThat(provider.earnings(IBM, SINCE))
                .extracting(EarningsEventDTO::getAnnouncementTiming,
                        EarningsEventDTO::getEstimatedEps, EarningsEventDTO::getReportedEps,
                        EarningsEventDTO::getSurprise, EarningsEventDTO::getStatus)
                .containsExactly(
                        tuple(EarningsAnnouncementTiming.BEFORE_MARKET_OPEN,
                                new BigDecimal("4.31"), null, null,
                                EarningsEventStatus.UPCOMING),
                        tuple(EarningsAnnouncementTiming.UNKNOWN, null, null, null,
                                EarningsEventStatus.REPORTED));
    }

    @Test
    void skipsEntriesWithoutValidAnnouncementDate() {
        gateway.body = """
                {"symbol": "IBM", "quarterlyEarnings": [
                    {"fiscalDateEnding": "2026-06-30", "reportedDate": "None"},
                    {"fiscalDateEnding": "2026-03-31", "reportedDate": "22.04.2026"},
                    {"fiscalDateEnding": "2025-12-31", "reportedDate": "2026-01-28",
                        "reportedEPS": "4.52"}
                ]}""";

        assertThat(provider.earnings(IBM, SINCE))
                .extracting(EarningsEventDTO::getFiscalPeriodEnd)
                .containsExactly(LocalDate.of(2025, 12, 31));
    }

    @Test
    void answersAnUnknownSymbolWithoutEarnings() {
        gateway.response = "earnings-unknown.json";

        assertThat(provider.earnings(new InstrumentIdentity("SAP", "XETR", null), SINCE))
                .isEmpty();
        assertThat(gateway.requests).containsExactly("EARNINGS SAP.DEX",
                "EARNINGS_CALENDAR horizon=3month");
    }

    @Test
    void doesNotLookUpListingsOfUnsupportedExchanges() {
        assertThat(provider.earnings(new InstrumentIdentity("ALV", "XFRA", null), SINCE))
                .isEmpty();
        assertThat(gateway.requests).isEmpty();
    }

    @Test
    void reportsAnExhaustedQuotaAsRateLimit() {
        gateway.response = "rate-limit.json";

        assertThatThrownBy(() -> provider.earnings(IBM, SINCE))
                .isInstanceOf(EarningsRateLimitException.class)
                .hasMessageContaining("25 requests per day");
    }

    @Test
    void reportsAnInvalidApiKeyAsUnavailable() {
        gateway.response = "invalid-api-key.json";

        assertThatThrownBy(() -> provider.earnings(IBM, SINCE))
                .isExactlyInstanceOf(EarningsDataUnavailableException.class)
                .hasMessageContaining("apikey is invalid or missing");
    }

    @Test
    void reportsAnInvalidResponseAsUnavailable() {
        gateway.body = "<html>Bad gateway</html>";

        assertThatThrownBy(() -> provider.earnings(IBM, SINCE))
                .isExactlyInstanceOf(EarningsDataUnavailableException.class)
                .hasMessage("Alpha Vantage answered EARNINGS with an invalid response");
    }

    @Test
    void reportsAResponseWithoutQuarterlyEarningsAsUnavailable() {
        gateway.body = "{\"symbol\": \"IBM\", \"annualEarnings\": []}";

        assertThatThrownBy(() -> provider.earnings(IBM, SINCE))
                .isExactlyInstanceOf(EarningsDataUnavailableException.class)
                .hasMessage("Alpha Vantage answered EARNINGS of IBM without a list of "
                        + "quarterly earnings");
    }

    @Test
    void addsTheUpcomingAnnouncementsOfTheCalendar() {
        gateway.body = MSFT_EARNINGS;
        gateway.calendar = "earnings-calendar.csv";

        final List<EarningsEventDTO> result = provider.earnings(MSFT, SINCE);

        assertThat(result)
                .extracting(EarningsEventDTO::getFiscalPeriodEnd,
                        EarningsEventDTO::getAnnouncementDate,
                        EarningsEventDTO::getAnnouncementTiming,
                        EarningsEventDTO::getEstimatedEps, EarningsEventDTO::getReportedEps,
                        EarningsEventDTO::getCurrency, EarningsEventDTO::getStatus)
                .containsExactly(
                        tuple(LocalDate.of(2026, 9, 30), LocalDate.of(2026, 10, 28),
                                EarningsAnnouncementTiming.AFTER_MARKET_CLOSE,
                                new BigDecimal("4.71"), null, "USD",
                                EarningsEventStatus.UPCOMING),
                        tuple(LocalDate.of(2026, 6, 30), LocalDate.of(2026, 7, 29),
                                EarningsAnnouncementTiming.AFTER_MARKET_CLOSE,
                                new BigDecimal("3.92"), new BigDecimal("4.12"), null,
                                EarningsEventStatus.REPORTED));
    }

    @Test
    void keepsAReportedQuarterOverItsCalendarEntry() {
        final LocalDate periodEnd = LocalDate.of(2026, 9, 30);
        final EarningsEventDTO reported = new EarningsEventDTO();
        reported.setFiscalPeriodEnd(periodEnd);
        reported.setAnnouncementDate(LocalDate.of(2026, 10, 21));
        reported.setReportedEps(new BigDecimal("2.95"));
        reported.setStatus(EarningsEventStatus.REPORTED);
        final EarningsEventDTO upcoming = new EarningsEventDTO();
        upcoming.setFiscalPeriodEnd(periodEnd);
        upcoming.setAnnouncementDate(LocalDate.of(2026, 10, 28));
        upcoming.setStatus(EarningsEventStatus.UPCOMING);
        final List<EarningsEventDTO> events = new ArrayList<>(List.of(reported));

        AlphaVantageEarningsDataProvider.add(events, upcoming);

        assertThat(events).containsExactly(reported);
    }

    @Test
    void readsTheCalendarOncePerRefreshInterval() {
        gateway.body = MSFT_EARNINGS;
        gateway.calendar = "earnings-calendar.csv";

        provider.earnings(MSFT, SINCE);
        provider.earnings(IBM, SINCE);

        assertThat(gateway.requests).containsExactly("EARNINGS MSFT",
                "EARNINGS_CALENDAR horizon=3month", "EARNINGS IBM");
    }

    @Test
    void leavesTheUpcomingAnnouncementsOutIfTheCalendarCannotBeRead() {
        gateway.body = MSFT_EARNINGS;
        gateway.calendar = "demo-key.json";

        assertThat(provider.earnings(MSFT, SINCE))
                .extracting(EarningsEventDTO::getAnnouncementDate,
                        EarningsEventDTO::getEstimatedEps)
                .containsExactly(tuple(LocalDate.of(2026, 10, 29), new BigDecimal("4.65")),
                        tuple(LocalDate.of(2026, 7, 29), new BigDecimal("3.92")));
        provider.earnings(MSFT, SINCE);
        assertThat(gateway.requests).containsExactly("EARNINGS MSFT",
                "EARNINGS_CALENDAR horizon=3month", "EARNINGS MSFT");
    }

    @Test
    void reportsAnExhaustedQuotaOfTheCalendarAsRateLimit() {
        gateway.body = MSFT_EARNINGS;
        gateway.calendar = "rate-limit.json";

        assertThatThrownBy(() -> provider.earnings(MSFT, SINCE))
                .isInstanceOf(EarningsRateLimitException.class)
                .hasMessageContaining("25 requests per day");
    }

    @Test
    void isOnlyAvailableWithAnApiKey() {
        assertThat(new AlphaVantageEarningsDataProvider(
                new AlphaVantageGateway(new FakeConfig(" ")), calendar, CLOCK).isAvailable())
                .isFalse();
        assertThat(provider.isAvailable()).isTrue();
    }

    private static final String MSFT_EARNINGS = """
            {"symbol": "MSFT", "quarterlyEarnings": [
                {"fiscalDateEnding": "2026-09-30", "reportedDate": "2026-10-29",
                    "reportedEPS": "None", "estimatedEPS": "4.65", "surprise": "None",
                    "surprisePercentage": "None", "reportTime": "post-market"},
                {"fiscalDateEnding": "2026-06-30", "reportedDate": "2026-07-29",
                    "reportedEPS": "4.12", "estimatedEPS": "3.92", "surprise": "0.2",
                    "surprisePercentage": "5.102", "reportTime": "post-market"}
            ]}""";

    private static final class FakeEarningsConfig implements AlphaVantageEarningsConfig {
        @Override
        public String horizon() {
            return "3month";
        }

        @Override
        public Duration calendarRefreshInterval() {
            return Duration.ofHours(12);
        }
    }

    private static final class FakeConfig implements AlphaVantageConfig {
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
     * Answers with a recorded response or the given body, parsed like Alpha Vantage's answers.
     */
    private static final class FakeGateway extends AlphaVantageGateway {
        private final List<String> requests = new ArrayList<>();
        private String response;
        private String body;
        private String calendar = "earnings-calendar-empty.csv";

        private FakeGateway() {
            super(new FakeConfig("key"));
        }

        @Override
        public JsonObject query(final String function, final String symbol) {
            requests.add(function + " " + symbol);
            return AlphaVantageGateway.parse(function, body == null ? read(response) : body);
        }

        @Override
        public String download(final String function, final Map<String, String> parameters) {
            requests.add(function + " " + parameters.entrySet()
                    .stream()
                    .map(Object::toString)
                    .collect(Collectors.joining("&")));
            return AlphaVantageGateway.parseCsv(function, read(calendar));
        }

        private static String read(final String name) {
            try (InputStream in = AlphaVantageEarningsDataProviderTest.class
                    .getResourceAsStream("/alpha-vantage/" + name)) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }
}
