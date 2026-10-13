package com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinanceInfo;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinanceQuote;

class YFinanceMarketDataProviderTest {
    private static final Instant NOW = Instant.parse("2026-10-13T12:00:00Z");

    private final FakeGateway gateway = new FakeGateway();
    private final YFinanceMarketDataProvider provider = new YFinanceMarketDataProvider(gateway,
            Clock.fixed(NOW, ZoneOffset.UTC));

    private static YFinanceQuote quote(final String symbol, final String exchange,
            final String quoteType) {
        final YFinanceQuote quote = new YFinanceQuote();
        quote.setSymbol(symbol);
        quote.setShortname(symbol + " short");
        quote.setExchange(exchange);
        quote.setExchDisp(exchange + " display");
        quote.setQuoteType(quoteType);
        return quote;
    }

    private static YFinanceInfo info(final String exchange, final String currency) {
        final YFinanceInfo info = new YFinanceInfo();
        info.setLongName("SAP SE");
        info.setQuoteType("EQUITY");
        info.setExchange(exchange);
        info.setExchangeName("XETRA");
        info.setCurrency(currency);
        info.setCountry("Germany");
        info.setRegularMarketPrice(new BigDecimal("197.28"));
        info.setMarketCap(new BigDecimal("227701424128"));
        info.setTrailingPE(new BigDecimal("28.93"));
        info.setPriceToSalesTrailing12Months(new BigDecimal("5.96"));
        info.setPegRatio(new BigDecimal("1.68"));
        info.setDividendYield(new BigDecimal("0.0133"));
        info.setProfitMargins(new BigDecimal("0.204"));
        return info;
    }

    @Test
    void mapsSearchHitsToTickerAndMicOfTheirExchange() {
        gateway.quotes = List.of(
                quote("SAP.DE", "GER", "EQUITY"),
                quote("SAP", "NYQ", "EQUITY"),
                quote("VWCE.DE", "GER", "ETF"),
                quote("BTC-USD", "CCC", "CRYPTOCURRENCY"),
                quote("^GDAXI", "GER", "INDEX"));

        final List<InstrumentDTO> result = provider.search("sap", 10);

        assertThat(result).extracting(InstrumentDTO::getSymbol, InstrumentDTO::getTicker,
                InstrumentDTO::getExchangeOperatingMic).containsExactly(
                        tuple("SAP.DE", "SAP", "XETR"),
                        tuple("SAP", "SAP", "XNYS"),
                        tuple("VWCE.DE", "VWCE", "XETR"),
                        tuple("BTC-USD", "BTC-USD", null),
                        tuple("^GDAXI", "^GDAXI", "XETR"));
        assertThat(result).extracting(InstrumentDTO::getAssetClass,
                InstrumentDTO::getAssetSubClass).containsExactly(
                        tuple(AssetClass.EQUITY,
                                AssetSubClass.STOCK),
                        tuple(AssetClass.EQUITY,
                                AssetSubClass.STOCK),
                        // the asset class of a fund is unknown
                        tuple(null, AssetSubClass.ETF),
                        tuple(null,
                                AssetSubClass.CRYPTOCURRENCY),
                        tuple(null, null));
        assertThat(result.getFirst().getName()).isEqualTo("SAP.DE short");
        assertThat(result.getFirst().getExchangeName()).isEqualTo("GER display");
        assertThat(result.getFirst().getProvider()).isEqualTo("yfinance");
    }

    @Test
    void readsTheCurrencyAndCountryOfAnInstrument() {
        gateway.infos.put("SAP.DE", info("GER", "EUR"));

        final InstrumentDTO result = provider.instrument("SAP.DE").orElseThrow();

        assertThat(result.getTicker()).isEqualTo("SAP");
        assertThat(result.getName()).isEqualTo("SAP SE");
        assertThat(result.getExchangeOperatingMic()).isEqualTo("XETR");
        assertThat(result.getExchangeName()).isEqualTo("XETRA");
        assertThat(result.getCurrency()).isEqualTo("EUR");
        assertThat(result.getCountryCode()).isEqualTo("DE");
        assertThat(result.getPrice()).isEqualByComparingTo("197.28");
        assertThat(provider.instrument("UNKNOWN")).isEmpty();
    }

    @Test
    void resolvesTheYahooSymbolOfASecurity() {
        assertThat(YFinanceMarketDataProvider.symbol(new InstrumentIdentity("sap", "XETR",
                null))).isEqualTo("SAP.DE");
        assertThat(YFinanceMarketDataProvider.symbol(new InstrumentIdentity("AAPL", "XNAS",
                null))).isEqualTo("AAPL");
        assertThat(YFinanceMarketDataProvider.symbol(new InstrumentIdentity("BTC-USD", null,
                null))).isEqualTo("BTC-USD");
        // a security created with the Yahoo symbol as ticker
        assertThat(YFinanceMarketDataProvider.symbol(new InstrumentIdentity("SAP.DE", "XXXX",
                null))).isEqualTo("SAP.DE");
    }

    @Test
    void mapsKeyFigures() {
        gateway.infos.put("SAP.DE", info("GER", "EUR"));

        final SecurityFundamentalsDTO result = provider
                .fundamentals(new InstrumentIdentity("SAP", "XETR", null))
                .orElseThrow();

        assertThat(result.getSymbol()).isEqualTo("SAP.DE");
        assertThat(result.getCurrency()).isEqualTo("EUR");
        assertThat(result.getPrice()).isEqualByComparingTo("197.28");
        assertThat(result.getMarketCap()).isEqualByComparingTo("227701424128");
        assertThat(result.getTrailingPe()).isEqualByComparingTo("28.93");
        assertThat(result.getPriceToSales()).isEqualByComparingTo("5.96");
        assertThat(result.getPegRatio()).isEqualByComparingTo("1.68");
        assertThat(result.getDividendYield()).isEqualByComparingTo("0.0133");
        assertThat(result.getProfitMargin()).isEqualByComparingTo("0.204");
        assertThat(result.getForwardPe()).isNull();
        assertThat(result.getRetrievedAt()).isEqualTo(NOW);
    }

    @Test
    void omitsAmountsInPence() {
        gateway.infos.put("VOD.L", info("LSE", "GBp"));

        final SecurityFundamentalsDTO result = provider
                .fundamentals(new InstrumentIdentity("VOD", "XLON", null))
                .orElseThrow();

        assertThat(result.getCurrency()).isNull();
        assertThat(result.getPrice()).isNull();
        assertThat(result.getMarketCap()).isNull();
        // ratios do not depend on the currency
        assertThat(result.getTrailingPe()).isEqualByComparingTo("28.93");
    }

    private static class FakeGateway extends YFinanceGateway {
        private List<YFinanceQuote> quotes = List.of();
        private final Map<String, YFinanceInfo> infos = new HashMap<>();

        FakeGateway() {
            super(null);
        }

        @Override
        public List<YFinanceQuote> search(final String query, final int limit) {
            return quotes;
        }

        @Override
        public Optional<YFinanceInfo> info(final String symbol) {
            return Optional.ofNullable(infos.get(symbol));
        }
    }
}
