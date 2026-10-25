package com.cycrilabs.vuestra.accounting.core.securityicons.logodev.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.accounting.core.securityicons.control.SecurityIconImage;
import com.cycrilabs.vuestra.accounting.core.securityicons.control.SecurityIdentifiers;

class LogoDevSecurityIconProviderTest {
    private static final String SAP_ISIN = "DE0007164600";
    private static final byte[] PNG = { (byte) 0x89, 'P', 'N', 'G' };

    private final FakeLogoDev server = new FakeLogoDev();

    private static SecurityIdentifiers stock(final String ticker, final String mic,
            final String isin) {
        return new SecurityIdentifiers(ticker, mic, isin, AssetSubClass.STOCK);
    }

    @Test
    void resolvesUsListingsByTheirPlainTicker() {
        assertThat(LogoDevSecurityIconProvider.path(stock("AAPL", "XNAS", "US0378331005")))
                .contains("ticker/AAPL");
    }

    @Test
    void resolvesOtherListingsByTheTickerWithTheSuffixOfTheirExchange() {
        assertThat(LogoDevSecurityIconProvider.path(stock("SAP", "XETR", SAP_ISIN)))
                .contains("ticker/SAP.DE");
        assertThat(LogoDevSecurityIconProvider.path(stock("azn", "xlon", null)))
                .contains("ticker/AZN.L");
    }

    @Test
    void resolvesListingsOnUnknownExchangesByTheirIsin() {
        assertThat(LogoDevSecurityIconProvider.path(stock("SAP", "XXXX", SAP_ISIN)))
                .contains("isin/" + SAP_ISIN);
    }

    @Test
    void resolvesSecuritiesWithoutExchangeByTheirIsin() {
        assertThat(LogoDevSecurityIconProvider.path(stock("SAP", null, " " + SAP_ISIN + " ")))
                .contains("isin/" + SAP_ISIN);
    }

    @Test
    void resolvesNothingWithoutKnownExchangeAndIsin() {
        assertThat(LogoDevSecurityIconProvider.path(stock("SAP", "XXXX", null))).isEmpty();
        assertThat(LogoDevSecurityIconProvider.path(stock("SAP", null, ""))).isEmpty();
        assertThat(LogoDevSecurityIconProvider.path(stock(null, "XETR", null))).isEmpty();
    }

    @Test
    void resolvesCryptoCurrenciesByTheirBaseCurrency() {
        assertThat(LogoDevSecurityIconProvider.path(
                new SecurityIdentifiers("BTC-USD", null, null, AssetSubClass.CRYPTOCURRENCY)))
                .contains("crypto/BTC");
        assertThat(LogoDevSecurityIconProvider.path(
                new SecurityIdentifiers("eth", null, null, AssetSubClass.CRYPTOCURRENCY)))
                .contains("crypto/ETH");
    }

    @Test
    void encodesTheIdentifiers() {
        assertThat(LogoDevSecurityIconProvider.path(stock("BRK B", "XNYS", null)))
                .contains("ticker/BRK%20B");
    }

    @Test
    void buildsTheUrlWithTheTokenAndTheImageSettings() {
        final LogoDevSecurityIconProvider provider = new LogoDevSecurityIconProvider(
                new FakeConfig("https://img.logo.dev/", "pk_test", false));

        assertThat(provider.url("ticker/SAP.DE", "pk_test")).isEqualTo(
                "https://img.logo.dev/ticker/SAP.DE?token=pk_test&size=128&format=png"
                        + "&fallback=404");
    }

    @Test
    void leavesTheMissingLogosToLogoDevIfMonogramsAreWanted() {
        final LogoDevSecurityIconProvider provider = new LogoDevSecurityIconProvider(
                new FakeConfig("https://img.logo.dev", "pk_test", true));

        assertThat(provider.url("ticker/AAPL", "pk_test")).isEqualTo(
                "https://img.logo.dev/ticker/AAPL?token=pk_test&size=128&format=png");
    }

    @Test
    void readsTheLogo() {
        server.answer(200, "image/png", PNG);

        final Optional<SecurityIconImage> image = provider().fetch(stock("SAP", "XETR", SAP_ISIN));

        assertThat(image).hasValueSatisfying(logo -> {
            assertThat(logo.mediaType()).isEqualTo("image/png");
            assertThat(logo.content()).isEqualTo(PNG);
        });
        assertThat(server.requests).containsExactly(
                "/ticker/SAP.DE?token=pk_test&size=128&format=png&fallback=404");
    }

    @Test
    void readsNoLogoIfLogoDevHasNone() {
        server.answer(404, "application/json", "{}".getBytes(StandardCharsets.UTF_8));

        assertThat(provider().fetch(stock("SAP", "XETR", SAP_ISIN))).isEmpty();
    }

    @Test
    void failsIfLogoDevAnswersWithAnError() {
        server.answer(401, "application/json", "{}".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> provider().fetch(stock("SAP", "XETR", SAP_ISIN)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("HTTP 401");
    }

    @Test
    void failsIfLogoDevAnswersWithoutImage() {
        server.answer(200, "text/html", "<html/>".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> provider().fetch(stock("SAP", "XETR", SAP_ISIN)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("text/html");
    }

    @Test
    void failsIfLogoDevCannotBeReached() {
        final LogoDevSecurityIconProvider provider = new LogoDevSecurityIconProvider(
                new FakeConfig("http://localhost:1", "pk_test", false));

        assertThatThrownBy(() -> provider.fetch(stock("SAP", "XETR", SAP_ISIN)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cannot be reached");
    }

    @Test
    void isUnavailableAndReadsNothingWithoutToken() {
        for (final String token : new String[] { null, " " }) {
            final LogoDevSecurityIconProvider provider = new LogoDevSecurityIconProvider(
                    new FakeConfig(server.url(), token, false));

            assertThat(provider.isAvailable()).isFalse();
            assertThat(provider.fetch(stock("AAPL", "XNAS", null))).isEmpty();
        }
        assertThat(server.requests).isEmpty();
    }

    @Test
    void readsNothingWithoutIdentifiers() {
        assertThat(provider().fetch(stock("SAP", null, null))).isEmpty();
        assertThat(server.requests).isEmpty();
    }

    private LogoDevSecurityIconProvider provider() {
        return new LogoDevSecurityIconProvider(new FakeConfig(server.url(), "pk_test", false));
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    private record FakeConfig(String url, String tokenValue, boolean monogramFallback)
            implements LogoDevConfig {
        @Override
        public Optional<String> token() {
            return Optional.ofNullable(tokenValue);
        }

        @Override
        public int size() {
            return 128;
        }

        @Override
        public String format() {
            return "png";
        }

        @Override
        public Duration timeout() {
            return Duration.ofSeconds(5);
        }
    }

    /**
     * Local stand-in for the Logo.dev CDN that records the requested paths with their query.
     */
    private static final class FakeLogoDev {
        private final HttpServer server;
        private final List<String> requests = new CopyOnWriteArrayList<>();
        private int status = 404;
        private String contentType = "application/json";
        private byte[] body = new byte[0];

        FakeLogoDev() {
            try {
                server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
            server.createContext("/", exchange -> {
                requests.add(exchange.getRequestURI().toString());
                exchange.getResponseHeaders().add("Content-Type", contentType);
                exchange.sendResponseHeaders(status, body.length == 0 ? -1 : body.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(body);
                }
            });
            server.start();
        }

        void answer(final int status, final String contentType, final byte[] body) {
            this.status = status;
            this.contentType = contentType;
            this.body = body;
        }

        String url() {
            return "http://localhost:" + server.getAddress().getPort();
        }

        void stop() {
            server.stop(0);
        }
    }
}
