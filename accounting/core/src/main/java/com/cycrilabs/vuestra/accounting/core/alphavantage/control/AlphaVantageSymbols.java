package com.cycrilabs.vuestra.accounting.core.alphavantage.control;

import static java.util.Map.entry;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import com.cycrilabs.vuestra.accounting.core.marketdata.control.InstrumentIdentity;

/**
 * Maps securities to the symbols of Alpha Vantage, shared by all data read from it.
 */
public final class AlphaVantageSymbols {
    /**
     * Suffix Alpha Vantage expects after the ticker of a listing, by the operating MIC of its
     * exchange; US listings have none. Securities of other exchanges are not looked up, so a
     * foreign listing is never mistaken for a US listing of the same ticker.
     */
    private static final Map<String, String> TICKER_SUFFIXES = Map.ofEntries(
            entry("XNAS", ""), entry("XNYS", ""), entry("XASE", ""), entry("ARCX", ""),
            entry("BATS", ""), entry("OTCM", ""),
            entry("XETR", ".DEX"), entry("XLON", ".LON"), entry("XTSE", ".TRT"),
            entry("XTSX", ".TRV"), entry("XBOM", ".BSE"), entry("XSHG", ".SHH"),
            entry("XSHE", ".SHZ"));

    private AlphaVantageSymbols() {
    }

    /**
     * The Alpha Vantage symbol of a security, e.g. {@code IBM} for IBM on the NYSE or
     * {@code TSCO.LON} for Tesco in London; empty for listings of other exchanges. Tickers
     * without exchange are used as they are, so a security can also be created with the Alpha
     * Vantage symbol as ticker.
     */
    public static Optional<String> symbol(final InstrumentIdentity identity) {
        final String ticker = identity.ticker().trim().toUpperCase(Locale.ROOT);
        if (identity.exchangeOperatingMic() == null) {
            return Optional.of(ticker);
        }
        return Optional.ofNullable(TICKER_SUFFIXES.get(
                        identity.exchangeOperatingMic().toUpperCase(Locale.ROOT)))
                .map(suffix -> ticker + suffix);
    }
}
