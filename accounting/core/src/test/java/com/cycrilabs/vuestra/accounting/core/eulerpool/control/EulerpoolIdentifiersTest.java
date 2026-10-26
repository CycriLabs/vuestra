package com.cycrilabs.vuestra.accounting.core.eulerpool.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

class EulerpoolIdentifiersTest {
    @Test
    void normalizesTheIsin() {
        assertThat(EulerpoolIdentifiers.isin(new InstrumentIdentity("ALV", "XETR",
                " de0008404005 "))).contains("DE0008404005");
        assertThat(EulerpoolIdentifiers.isin(new InstrumentIdentity("ALV", "XETR", " ")))
                .isEmpty();
    }

    @Test
    void looksUpOnlyUsListingsByTicker() {
        assertThat(EulerpoolIdentifiers.usTicker(new InstrumentIdentity(" ibm ", "XNYS", null)))
                .contains("IBM");
        assertThat(EulerpoolIdentifiers.usTicker(new InstrumentIdentity("ALV", "XETR", null)))
                .isEmpty();
        assertThat(EulerpoolIdentifiers.usTicker(new InstrumentIdentity("ALV", null, null)))
                .isEmpty();
    }
}
