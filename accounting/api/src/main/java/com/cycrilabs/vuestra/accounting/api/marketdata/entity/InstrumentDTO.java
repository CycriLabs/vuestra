package com.cycrilabs.vuestra.accounting.api.marketdata.entity;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;

/**
 * Instrument known to a market data provider, mapped to the attributes of a security. Attributes
 * the provider does not know are {@code null}.
 */
@Getter
@Setter
@NoArgsConstructor
public class InstrumentDTO {
    /**
     * Id of the provider, e.g. {@code yfinance}.
     */
    private String provider;
    /**
     * Symbol of the instrument at the provider, e.g. {@code SAP.DE}.
     */
    private String symbol;
    /**
     * Ticker of the instrument on its exchange, e.g. {@code SAP}.
     */
    private String ticker;
    private String name;
    /**
     * Display name of the exchange, e.g. {@code XETRA}.
     */
    private String exchangeName;
    private String exchangeOperatingMic;
    private String currency;
    private String countryCode;
    private String isin;
    private AssetClass assetClass;
    private AssetSubClass assetSubClass;
    /**
     * URL the icon of the security, e.g. the company logo, is loaded from; {@code null} if none
     * is available. The image itself can still be missing (404), so clients need a fallback.
     */
    private String iconUrl;
    private String sector;
    private String industry;
    /**
     * Current price in the {@link #currency}; only known when reading a single instrument.
     */
    private BigDecimal price;
}
