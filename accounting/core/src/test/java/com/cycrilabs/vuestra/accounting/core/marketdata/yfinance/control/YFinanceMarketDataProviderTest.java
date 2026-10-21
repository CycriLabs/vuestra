package com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.io.StringReader;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import jakarta.json.Json;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.QuoteDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;
import com.cycrilabs.vuestra.accounting.core.marketdata.control.SecurityMarketData;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinanceInfo;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinancePrice;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinanceQuote;
import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinanceSummary;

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

    @Test
    void readsTheQuoteOfASecurity() {
        gateway.prices.put("SAP.DE", """
                {"quoteSummary": {"result": [{"price": {"maxAge": 1,
                    "regularMarketChangePercent": {"raw": 0.0071, "fmt": "0.71%"},
                    "regularMarketTime": 1792164900,
                    "priceHint": {"raw": 2, "fmt": "2", "longFmt": "2"},
                    "regularMarketPrice": {"raw": 197.28, "fmt": "197.28"},
                    "exchange": "GER", "exchangeName": "XETRA", "marketState": "REGULAR",
                    "quoteType": "EQUITY", "symbol": "SAP.DE", "shortName": "SAP SE",
                    "longName": "SAP SE", "currency": "EUR", "currencySymbol": "€"}}],
                    "error": null}}
                """);

        final QuoteDTO result = provider.quote(new InstrumentIdentity("SAP", "XETR", null))
                .orElseThrow();

        assertThat(result.getPrice()).isEqualByComparingTo("197.28");
        assertThat(result.getCurrency()).isEqualTo("EUR");
        assertThat(result.getPriceTime()).isEqualTo(Instant.parse("2026-10-16T15:35:00Z"));
        assertThat(result.getPriceDate()).isEqualTo(LocalDate.parse("2026-10-16"));
        assertThat(result.getProvider()).isEqualTo("yfinance");
    }

    @Test
    void readsThePriceAndTheKeyFiguresWithOneSummary() {
        gateway.summaries.put("SAP.DE", """
                {"quoteSummary": {"result": [{"price": {"maxAge": 1,
                    "regularMarketTime": 1792164900,
                    "regularMarketPrice": {"raw": 197.28, "fmt": "197.28"},
                    "exchange": "GER", "currency": "EUR"},
                    "summaryDetail": {"trailingPE": {"raw": 28.93, "fmt": "28.93"},
                    "dividendYield": {"raw": 0.0133, "fmt": "1.33%"}},
                    "assetProfile": {"sector": "Technology"}}], "error": null}}
                """);

        final SecurityMarketData result =
                provider.marketData(new InstrumentIdentity("SAP", "XETR", null));

        assertThat(gateway.summaryRequests).containsExactly("SAP.DE");
        assertThat(result.quote().getPrice()).isEqualByComparingTo("197.28");
        assertThat(result.quote().getPriceDate()).isEqualTo(LocalDate.parse("2026-10-16"));
        assertThat(result.fundamentals().getSymbol()).isEqualTo("SAP.DE");
        assertThat(result.fundamentals().getPrice()).isEqualByComparingTo("197.28");
        assertThat(result.fundamentals().getTrailingPe()).isEqualByComparingTo("28.93");
        assertThat(result.fundamentals().getDividendYield()).isEqualByComparingTo("0.0133");
        assertThat(result.fundamentals().getSector()).isEqualTo("Technology");
        assertThat(result.fundamentals().getRetrievedAt()).isEqualTo(NOW);
    }

    @Test
    void hasNoMarketDataOfAnUnknownSecurity() {
        final SecurityMarketData result =
                provider.marketData(new InstrumentIdentity("NOPE", "XETR", null));

        assertThat(result.quote()).isNull();
        assertThat(result.fundamentals()).isNull();
    }

    @Test
    void convertsAQuoteInPenceToPounds() {
        gateway.prices.put("VOD.L", """
                {"quoteSummary": {"result": [{"price": {"maxAge": 1,
                    "regularMarketTime": 1792164916,
                    "priceHint": {"raw": 2, "fmt": "2", "longFmt": "2"},
                    "regularMarketPrice": {"raw": 72.38, "fmt": "72.38"},
                    "exchange": "LSE", "exchangeName": "LSE", "marketState": "REGULAR",
                    "quoteType": "EQUITY", "symbol": "VOD.L",
                    "shortName": "VODAFONE GROUP PLC ORD USD0.20", "longName": "Vodafone Group Plc",
                    "currency": "GBp", "currencySymbol": "£"}}], "error": null}}
                """);

        final QuoteDTO result = provider.quote(new InstrumentIdentity("VOD", "XLON", null))
                .orElseThrow();

        assertThat(result.getPrice()).isEqualByComparingTo("0.7238");
        assertThat(result.getCurrency()).isEqualTo("GBP");
        assertThat(result.getPriceTime()).isEqualTo(Instant.parse("2026-10-16T15:35:16Z"));
    }

    @Test
    void datesAQuoteByTheTradingDayOfItsExchange() {
        gateway.prices.put("BHP.AX", """
                {"quoteSummary": {"result": [{"price": {"maxAge": 1,
                    "regularMarketTime": 1791847800,
                    "regularMarketPrice": {"raw": 41.12, "fmt": "41.12"},
                    "exchange": "ASX", "exchangeName": "ASX", "quoteType": "EQUITY",
                    "symbol": "BHP.AX", "currency": "AUD"}}], "error": null}}
                """);

        final QuoteDTO result = provider.quote(new InstrumentIdentity("BHP", "XASX", null))
                .orElseThrow();

        // 23:30 UTC is already the next morning in Sydney
        assertThat(result.getPriceTime()).isEqualTo(Instant.parse("2026-10-12T23:30:00Z"));
        assertThat(result.getPriceDate()).isEqualTo(LocalDate.parse("2026-10-13"));
    }

    @Test
    void hasNoQuoteOfAnUnknownSecurity() {
        gateway.prices.put("NOPE", """
                {"quoteSummary": {"result": null, "error": {"code": "Not Found",
                    "description": "Quote not found for symbol: NOPE"}}}
                """);

        assertThat(provider.quote(new InstrumentIdentity("NOPE", null, null))).isEmpty();
        // a symbol Yahoo Finance answers with 404
        assertThat(provider.quote(new InstrumentIdentity("MISSING", null, null))).isEmpty();
    }

    @Test
    void hasNoQuoteWithoutPrice() {
        gateway.prices.put("SAP.DE", """
                {"quoteSummary": {"result": [{"price": {"maxAge": 1,
                    "regularMarketPrice": {}, "exchange": "GER", "currency": "EUR"}}],
                    "error": null}}
                """);

        assertThat(provider.quote(new InstrumentIdentity("SAP", "XETR", null))).isEmpty();
    }

    private static class FakeGateway extends YFinanceGateway {
        private List<YFinanceQuote> quotes = List.of();
        private final Map<String, YFinanceInfo> infos = new HashMap<>();
        /**
         * Recorded bodies of the quote summary by symbol.
         */
        private final Map<String, String> prices = new HashMap<>();
        /**
         * Recorded bodies of the full quote summary by symbol.
         */
        private final Map<String, String> summaries = new HashMap<>();
        private final List<String> summaryRequests = new ArrayList<>();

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

        @Override
        public Optional<YFinanceSummary> summary(final String symbol) {
            summaryRequests.add(symbol);
            return Optional.ofNullable(summaries.get(symbol)).flatMap(body -> QuoteSummary
                    .toSummary(symbol, Json.createReader(new StringReader(body)).readObject()));
        }

        @Override
        public Optional<YFinancePrice> price(final String symbol) {
            return Optional.ofNullable(prices.get(symbol)).flatMap(body -> QuoteSummary.toPrice(
                    symbol, Json.createReader(new StringReader(body)).readObject()));
        }
    }
}
