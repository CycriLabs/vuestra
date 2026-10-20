package com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity;

import java.math.BigDecimal;
import java.time.Instant;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Current price of a symbol from the {@code price} module of the Yahoo Finance quote summary,
 * with its names and units. Missing fields are {@code null}.
 */
@Getter
@Setter
@NoArgsConstructor
public class YFinancePrice {
    private String symbol;
    private String exchange;
    /**
     * Currency as Yahoo names it, e.g. {@code GBp} for prices in pence.
     */
    private String currency;
    private BigDecimal regularMarketPrice;
    private Instant regularMarketTime;
}
