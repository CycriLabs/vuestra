package com.cycrilabs.vuestra.accounting.core.marketdata.control;

/**
 * Identity of a security as known to the domain; each provider resolves it to its own symbol.
 *
 * @param ticker
 *         ticker of the security on its exchange
 * @param exchangeOperatingMic
 *         ISO 10383 operating MIC of the exchange; {@code null} if not traded on an exchange
 * @param isin
 *         ISO 6166 ISIN; {@code null} if unknown
 */
public record InstrumentIdentity(String ticker, String exchangeOperatingMic, String isin) {
}
