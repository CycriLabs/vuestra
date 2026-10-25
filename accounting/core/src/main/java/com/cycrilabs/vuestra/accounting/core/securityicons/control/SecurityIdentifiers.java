package com.cycrilabs.vuestra.accounting.core.securityicons.control;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;

/**
 * Identifiers of a security an icon is resolved by; each {@link SecurityIconProvider} picks the
 * ones it supports.
 *
 * @param ticker
 *         ticker of the security on its exchange
 * @param exchangeOperatingMic
 *         ISO 10383 operating MIC of the exchange; {@code null} if not traded on an exchange
 * @param isin
 *         ISO 6166 ISIN; {@code null} if unknown
 * @param assetSubClass
 *         sub class of the security, e.g. to tell crypto currencies apart; {@code null} if
 *         unknown
 */
public record SecurityIdentifiers(String ticker, String exchangeOperatingMic, String isin,
        AssetSubClass assetSubClass) {
    public static SecurityIdentifiers of(final Security security) {
        return new SecurityIdentifiers(security.getTicker(), security.getExchangeOperatingMic(),
                security.getIsin(), security.getAssetSubClass());
    }

    public static SecurityIdentifiers of(final InstrumentDTO instrument) {
        return new SecurityIdentifiers(instrument.getTicker(),
                instrument.getExchangeOperatingMic(), instrument.getIsin(),
                instrument.getAssetSubClass());
    }
}
