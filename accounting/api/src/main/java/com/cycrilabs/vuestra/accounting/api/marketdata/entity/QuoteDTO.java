package com.cycrilabs.vuestra.accounting.api.marketdata.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Current price of a security at a market data provider.
 */
@Getter
@Setter
@NoArgsConstructor
public class QuoteDTO {
    private BigDecimal price;
    /**
     * ISO 4217 code of the currency of the price.
     */
    private String currency;
    /**
     * Instant of the quote; {@code null} if the provider only knows the day.
     */
    private Instant priceTime;
    /**
     * Trading day of the quote at its exchange.
     */
    private LocalDate priceDate;
    private String provider;
}
