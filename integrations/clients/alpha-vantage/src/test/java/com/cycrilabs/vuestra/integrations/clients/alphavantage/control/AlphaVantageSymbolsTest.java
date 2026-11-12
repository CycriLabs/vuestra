package com.cycrilabs.vuestra.integrations.clients.alphavantage.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentIdentity;

class AlphaVantageSymbolsTest {
    @Test
    void mapsTheTickerToTheSymbolOfItsExchange() {
        assertThat(AlphaVantageSymbols.symbol(new InstrumentIdentity("ibm", "XNYS", null)))
                .contains("IBM");
        assertThat(AlphaVantageSymbols.symbol(new InstrumentIdentity("TSCO", "XLON", null)))
                .contains("TSCO.LON");
        assertThat(AlphaVantageSymbols.symbol(new InstrumentIdentity(" msft ", null, null)))
                .contains("MSFT");
        assertThat(AlphaVantageSymbols.symbol(new InstrumentIdentity("ALV", "XFRA", null)))
                .isEmpty();
    }
}
