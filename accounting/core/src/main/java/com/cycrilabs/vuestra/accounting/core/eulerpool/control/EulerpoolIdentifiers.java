package com.cycrilabs.vuestra.accounting.core.eulerpool.control;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

/**
 * Identifiers Eulerpool is asked for a security with, shared by all data read from it.
 * Securities are looked up by ISIN, as tickers are ambiguous across exchanges, e.g. {@code ALV}
 * is Autoliv and not Allianz; only US listings may be looked up by ticker.
 */
public final class EulerpoolIdentifiers {
    /**
     * Operating MICs of the US exchanges whose listings may be looked up by ticker.
     */
    private static final Set<String> US_EXCHANGES = Set.of("XNAS", "XNYS", "XASE", "ARCX",
            "BATS", "OTCM");

    private EulerpoolIdentifiers() {
    }

    public static Optional<String> isin(final InstrumentIdentity identity) {
        return Optional.ofNullable(identity.isin())
                .map(isin -> isin.trim().toUpperCase(Locale.ROOT))
                .filter(isin -> !isin.isEmpty());
    }

    /**
     * The ticker of a US listing; empty for listings of other or unknown exchanges.
     */
    public static Optional<String> usTicker(final InstrumentIdentity identity) {
        return Optional.ofNullable(identity.exchangeOperatingMic())
                .map(mic -> mic.toUpperCase(Locale.ROOT))
                .filter(US_EXCHANGES::contains)
                .map(mic -> identity.ticker().trim().toUpperCase(Locale.ROOT));
    }
}
