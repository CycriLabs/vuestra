package com.cycrilabs.vuestra.accounting.core.securityicons.logodev.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.accounting.core.securityicons.control.SecurityIdentifiers;

class LogoDevSecurityIconProviderTest {
    private static final String SAP_ISIN = "DE0007164600";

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

        assertThat(provider.iconUrl(stock("SAP", "XETR", SAP_ISIN))).contains(
                "https://img.logo.dev/ticker/SAP.DE?token=pk_test&size=128&format=png"
                        + "&fallback=404");
    }

    @Test
    void leavesTheMissingLogosToLogoDevIfMonogramsAreWanted() {
        final LogoDevSecurityIconProvider provider = new LogoDevSecurityIconProvider(
                new FakeConfig("https://img.logo.dev", "pk_test", true));

        assertThat(provider.iconUrl(stock("AAPL", "XNAS", null))).contains(
                "https://img.logo.dev/ticker/AAPL?token=pk_test&size=128&format=png");
    }

    @Test
    void resolvesNoIconWithoutToken() {
        assertThat(new LogoDevSecurityIconProvider(new FakeConfig("https://img.logo.dev", null,
                false)).iconUrl(stock("AAPL", "XNAS", null))).isEmpty();
        assertThat(new LogoDevSecurityIconProvider(new FakeConfig("https://img.logo.dev", " ",
                false)).iconUrl(stock("AAPL", "XNAS", null))).isEmpty();
    }

    @Test
    void resolvesNoIconWithoutIdentifiers() {
        final LogoDevSecurityIconProvider provider = new LogoDevSecurityIconProvider(
                new FakeConfig("https://img.logo.dev", "pk_test", false));

        assertThat(provider.iconUrl(stock("SAP", null, null))).isEmpty();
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
    }
}
