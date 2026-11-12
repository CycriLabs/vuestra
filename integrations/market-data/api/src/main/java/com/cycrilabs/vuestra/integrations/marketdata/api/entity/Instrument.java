package com.cycrilabs.vuestra.integrations.marketdata.api.entity;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentType;

/**
 * Instrument known to a market data provider. Attributes the provider does not know are
 * {@code null}.
 */
@Getter
@Setter
@NoArgsConstructor
public class Instrument {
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
    /**
     * Type of the instrument; {@code null} if unknown or none of the known types.
     */
    private InstrumentType type;
    private String sector;
    private String industry;
    /**
     * Current price in the {@link #currency}; only known when reading a single instrument.
     */
    private BigDecimal price;
}
