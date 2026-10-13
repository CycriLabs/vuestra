package com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Key figures of a symbol, flattened from the modules of the Yahoo Finance quote summary with
 * their names and units. Missing figures are {@code null}.
 */
@Getter
@Setter
@NoArgsConstructor
public class YFinanceInfo {
    private String symbol;
    private String shortName;
    private String longName;
    private String quoteType;
    private String exchange;
    /**
     * Display name of the exchange, e.g. {@code XETRA}.
     */
    private String exchangeName;
    /**
     * Currency of the prices; Yahoo uses e.g. {@code GBp} for prices in pence.
     */
    private String currency;
    /**
     * English name of the country of the company, e.g. {@code Germany}.
     */
    private String country;
    private String sector;
    private String industry;
    private BigDecimal currentPrice;
    private BigDecimal regularMarketPrice;
    private BigDecimal marketCap;
    private BigDecimal trailingPE;
    private BigDecimal forwardPE;
    private BigDecimal priceToSalesTrailing12Months;
    private BigDecimal priceToBook;
    private BigDecimal pegRatio;
    private BigDecimal enterpriseToEbitda;
    /**
     * Dividend yield as a fraction, e.g. {@code 0.0133}.
     */
    private BigDecimal dividendYield;
    private BigDecimal trailingEps;
    private BigDecimal beta;
    private BigDecimal fiftyTwoWeekHigh;
    private BigDecimal fiftyTwoWeekLow;
    private BigDecimal profitMargins;
    private BigDecimal returnOnEquity;
}
