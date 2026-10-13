package com.cycrilabs.vuestra.accounting.api.marketdata.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Key figures of a security at a market data provider. Figures the provider does not know are
 * {@code null}; ratios and yields are fractions, e.g. {@code 0.0133} for 1.33 %.
 */
@Getter
@Setter
@NoArgsConstructor
public class SecurityFundamentalsDTO {
    private UUID securityId;
    private String provider;
    private String symbol;
    /**
     * Currency of the price, the market capitalization and the earnings per share.
     */
    private String currency;
    private BigDecimal price;
    private BigDecimal marketCap;
    private BigDecimal trailingPe;
    private BigDecimal forwardPe;
    private BigDecimal priceToSales;
    private BigDecimal priceToBook;
    private BigDecimal pegRatio;
    private BigDecimal enterpriseToEbitda;
    private BigDecimal dividendYield;
    private BigDecimal trailingEps;
    private BigDecimal beta;
    private BigDecimal fiftyTwoWeekHigh;
    private BigDecimal fiftyTwoWeekLow;
    private BigDecimal profitMargin;
    private BigDecimal returnOnEquity;
    private String sector;
    private String industry;
    private Instant retrievedAt;
}
