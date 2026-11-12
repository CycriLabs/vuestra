package com.cycrilabs.vuestra.integrations.securityicons.api.entity;

import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentType;

/**
 * Identifiers of a security an icon is resolved by; each provider picks the ones it supports.
 *
 * @param ticker
 *         ticker of the security on its exchange
 * @param exchangeOperatingMic
 *         ISO 10383 operating MIC of the exchange; {@code null} if not traded on an exchange
 * @param isin
 *         ISO 6166 ISIN; {@code null} if unknown
 * @param type
 *         type of the security, e.g. to tell crypto currencies apart; {@code null} if unknown
 */
public record SecurityIdentifiers(String ticker, String exchangeOperatingMic, String isin,
        InstrumentType type) {
}
