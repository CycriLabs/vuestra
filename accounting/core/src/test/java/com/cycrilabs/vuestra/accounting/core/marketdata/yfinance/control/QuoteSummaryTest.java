package com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.StringReader;

import jakarta.json.Json;
import jakarta.json.JsonObject;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity.YFinanceInfo;

class QuoteSummaryTest {
    private static JsonObject json(final String text) {
        return Json.createReader(new StringReader(text)).readObject();
    }

    @Test
    void flattensTheModules() {
        final YFinanceInfo info = QuoteSummary.toInfo("SAP.DE", json("""
                {"quoteSummary": {"result": [{
                    "price": {"quoteType": "EQUITY", "exchange": "GER", "exchangeName": "XETRA",
                        "shortName": "SAP SE   I", "longName": "SAP SE", "currency": "EUR",
                        "regularMarketPrice": {"raw": 197.28, "fmt": "197.28"},
                        "marketCap": {"raw": 227701424128, "fmt": "227.7B"}},
                    "summaryDetail": {"trailingPE": {"raw": 28.926685, "fmt": "28.93"},
                        "dividendYield": {"raw": 0.0133, "fmt": "1.33%"},
                        "forwardPE": {}, "beta": {"raw": 0.758, "fmt": "0.76"}},
                    "defaultKeyStatistics": {"forwardPE": {"raw": 23.56, "fmt": "23.56"},
                        "pegRatio": {"raw": 1.68, "fmt": "1.68"},
                        "priceToSalesTrailing12Months": {}},
                    "financialData": {"currentPrice": {"raw": 197.3, "fmt": "197.30"},
                        "returnOnEquity": {"raw": 0.18321, "fmt": "18.32%"}},
                    "assetProfile": {"country": "Germany", "sector": "Technology"}
                }], "error": null}}
                """)).orElseThrow();

        assertThat(info.getSymbol()).isEqualTo("SAP.DE");
        assertThat(info.getLongName()).isEqualTo("SAP SE");
        assertThat(info.getShortName()).isEqualTo("SAP SE   I");
        assertThat(info.getQuoteType()).isEqualTo("EQUITY");
        assertThat(info.getExchange()).isEqualTo("GER");
        assertThat(info.getExchangeName()).isEqualTo("XETRA");
        assertThat(info.getCurrency()).isEqualTo("EUR");
        assertThat(info.getCountry()).isEqualTo("Germany");
        assertThat(info.getIndustry()).isNull();
        assertThat(info.getRegularMarketPrice()).isEqualByComparingTo("197.28");
        assertThat(info.getCurrentPrice()).isEqualByComparingTo("197.3");
        assertThat(info.getMarketCap()).isEqualByComparingTo("227701424128");
        assertThat(info.getTrailingPE()).isEqualByComparingTo("28.926685");
        // an empty figure of one module falls back to another module
        assertThat(info.getForwardPE()).isEqualByComparingTo("23.56");
        assertThat(info.getPriceToSalesTrailing12Months()).isNull();
        assertThat(info.getDividendYield()).isEqualByComparingTo("0.0133");
        assertThat(info.getPegRatio()).isEqualByComparingTo("1.68");
        assertThat(info.getBeta()).isEqualByComparingTo("0.758");
        assertThat(info.getReturnOnEquity()).isEqualByComparingTo("0.18321");
    }

    @Test
    void isEmptyWithoutResult() {
        assertThat(QuoteSummary.toInfo("NOPE", json("""
                {"quoteSummary": {"result": null, "error": {"code": "Not Found"}}}
                """))).isEmpty();
        assertThat(QuoteSummary.toInfo("NOPE", json("""
                {"quoteSummary": {"result": [], "error": null}}
                """))).isEmpty();
    }
}
