package com.cycrilabs.vuestra.accounting.core.dividends.alphavantage.control;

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
import java.util.Optional;

import jakarta.json.JsonObject;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendRateLimitException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendStatus;
import com.cycrilabs.vuestra.accounting.core.alphavantage.control.AlphaVantageConfig;
import com.cycrilabs.vuestra.accounting.core.alphavantage.control.AlphaVantageGateway;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

/**
 * Tests against responses recorded from Alpha Vantage in October 2026.
 */
class AlphaVantageDividendDataProviderTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 10, 25);
    private static final LocalDate SINCE = LocalDate.of(2023, 1, 1);
    private static final InstrumentIdentity IBM = new InstrumentIdentity("ibm", "XNYS", null);

    private final FakeGateway gateway = new FakeGateway();
    private final AlphaVantageDividendDataProvider provider =
            new AlphaVantageDividendDataProvider(gateway,
                    Clock.fixed(Instant.parse("2026-10-25T10:00:00Z"), ZoneOffset.UTC));

    @Test
    void readsPastAndDeclaredDividendsSinceTheGivenDay() {
        gateway.response = "dividends-ibm.json";

        final List<DividendEventDTO> result = provider.dividends(IBM, SINCE);

        assertThat(gateway.requests).containsExactly("DIVIDENDS IBM");
        assertThat(result)
                .extracting(DividendEventDTO::getExDate, DividendEventDTO::getDeclarationDate,
                        DividendEventDTO::getRecordDate, DividendEventDTO::getPaymentDate,
                        DividendEventDTO::getAmountPerShare, DividendEventDTO::getStatus)
                .containsExactly(
                        tuple(LocalDate.of(2026, 11, 10), LocalDate.of(2026, 10, 21),
                                LocalDate.of(2026, 11, 10), LocalDate.of(2026, 12, 10),
                                new BigDecimal("1.69"), DividendStatus.ANNOUNCED),
                        tuple(LocalDate.of(2026, 8, 10), LocalDate.of(2026, 7, 22),
                                LocalDate.of(2026, 8, 10), LocalDate.of(2026, 9, 10),
                                new BigDecimal("1.69"), DividendStatus.PAID),
                        tuple(LocalDate.of(2026, 5, 8), LocalDate.of(2026, 4, 22),
                                LocalDate.of(2026, 5, 8), LocalDate.of(2026, 6, 10),
                                new BigDecimal("1.69"), DividendStatus.PAID),
                        tuple(LocalDate.of(2026, 2, 10), LocalDate.of(2026, 1, 28),
                                LocalDate.of(2026, 2, 10), LocalDate.of(2026, 3, 10),
                                new BigDecimal("1.68"), DividendStatus.PAID));
        assertThat(result).extracting(DividendEventDTO::getCurrency).containsOnlyNulls();
        assertThat(result).extracting(DividendEventDTO::getSecurityId).containsOnlyNulls();
    }

    @Test
    void mapsNoneToUnknownDates() {
        gateway.response = "dividends-ibm.json";

        final List<DividendEventDTO> result = provider.dividends(IBM, LocalDate.of(2020, 1, 1));

        assertThat(result).last()
                .extracting(DividendEventDTO::getExDate, DividendEventDTO::getDeclarationDate,
                        DividendEventDTO::getPaymentDate, DividendEventDTO::getStatus)
                .containsExactly(LocalDate.of(2020, 11, 9), null, null, DividendStatus.PAID);
    }

    @Test
    void treatsADividendWithPassedExDateButFuturePaymentAsAnnounced() {
        gateway.response = "dividends-ibm.json";

        final List<DividendEventDTO> result = AlphaVantageDividendDataProvider.toEvents("IBM",
                gateway.query("DIVIDENDS", "IBM"), SINCE, LocalDate.of(2026, 11, 20));

        assertThat(result).first()
                .extracting(DividendEventDTO::getStatus)
                .isEqualTo(DividendStatus.ANNOUNCED);
    }

    @Test
    void answersAnUnknownSymbolWithoutDividends() {
        gateway.response = "dividends-unknown.json";

        assertThat(provider.dividends(new InstrumentIdentity("SAP", "XETR", null), SINCE))
                .isEmpty();
        assertThat(gateway.requests).containsExactly("DIVIDENDS SAP.DEX");
    }

    @Test
    void doesNotLookUpListingsOfUnsupportedExchanges() {
        assertThat(provider.dividends(new InstrumentIdentity("ALV", "XFRA", null), SINCE))
                .isEmpty();
        assertThat(gateway.requests).isEmpty();
    }

    @Test
    void mapsTheTickerToTheSymbolOfItsExchange() {
        assertThat(AlphaVantageDividendDataProvider.symbol(IBM)).contains("IBM");
        assertThat(AlphaVantageDividendDataProvider.symbol(
                new InstrumentIdentity("TSCO", "XLON", null))).contains("TSCO.LON");
        assertThat(AlphaVantageDividendDataProvider.symbol(
                new InstrumentIdentity(" msft ", null, null))).contains("MSFT");
        assertThat(AlphaVantageDividendDataProvider.symbol(
                new InstrumentIdentity("ALV", "XFRA", null))).isEmpty();
    }

    @Test
    void reportsAnExhaustedQuotaAsRateLimit() {
        gateway.response = "rate-limit.json";

        assertThatThrownBy(() -> provider.dividends(IBM, SINCE))
                .isInstanceOf(DividendRateLimitException.class)
                .hasMessageContaining("25 requests per day");
    }

    @Test
    void reportsAnInvalidApiKeyAsUnavailable() {
        gateway.response = "invalid-api-key.json";

        assertThatThrownBy(() -> provider.dividends(IBM, SINCE))
                .isExactlyInstanceOf(DividendDataUnavailableException.class)
                .hasMessageContaining("apikey is invalid or missing");
    }

    @Test
    void reportsOtherInformationAsUnavailable() {
        gateway.response = "demo-key.json";

        assertThatThrownBy(() -> provider.dividends(IBM, SINCE))
                .isExactlyInstanceOf(DividendDataUnavailableException.class)
                .hasMessageContaining("demo");
    }

    @Test
    void reportsAnInvalidResponseAsUnavailable() {
        gateway.body = "<html>Bad gateway</html>";

        assertThatThrownBy(() -> provider.dividends(IBM, SINCE))
                .isExactlyInstanceOf(DividendDataUnavailableException.class)
                .hasMessage("Alpha Vantage answered DIVIDENDS with an invalid response");
    }

    @Test
    void reportsAResponseWithoutDividendsAsUnavailable() {
        gateway.body = "{\"symbol\": \"IBM\"}";

        assertThatThrownBy(() -> provider.dividends(IBM, SINCE))
                .isExactlyInstanceOf(DividendDataUnavailableException.class)
                .hasMessage("Alpha Vantage answered DIVIDENDS of IBM without a list of "
                        + "dividends");
    }

    @Test
    void skipsEntriesWithoutValidExDateOrAmount() {
        gateway.body = """
                {"symbol": "IBM", "data": [
                    {"ex_dividend_date": "None", "amount": "1.69"},
                    {"ex_dividend_date": "2026-02-10", "amount": "None"},
                    {"ex_dividend_date": "2026-03-10", "amount": "0"},
                    {"ex_dividend_date": "2026-05-08", "payment_date": "2026-06-10",
                        "amount": "1.69"}
                ]}""";

        assertThat(provider.dividends(IBM, SINCE))
                .extracting(DividendEventDTO::getExDate)
                .containsExactly(LocalDate.of(2026, 5, 8));
    }

    @Test
    void isOnlyAvailableWithAnApiKey() {
        assertThat(new AlphaVantageDividendDataProvider(
                new AlphaVantageGateway(new FakeConfig(" ")), Clock.systemUTC()).isAvailable())
                .isFalse();
        assertThat(provider.isAvailable()).isTrue();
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

        private FakeGateway() {
            super(new FakeConfig("key"));
        }

        @Override
        public JsonObject query(final String function, final String symbol) {
            requests.add(function + " " + symbol);
            return AlphaVantageGateway.parse(function, body == null ? read(response) : body);
        }

        private static String read(final String name) {
            try (InputStream in = AlphaVantageDividendDataProviderTest.class
                    .getResourceAsStream("/alpha-vantage/" + name)) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }
}
