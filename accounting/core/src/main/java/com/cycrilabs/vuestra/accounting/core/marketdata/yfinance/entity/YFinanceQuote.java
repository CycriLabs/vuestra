package com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Search hit of the Yahoo Finance search.
 */
@Getter
@Setter
@NoArgsConstructor
public class YFinanceQuote {
    private String symbol;
    private String shortname;
    private String longname;
    /**
     * Yahoo code of the exchange, e.g. {@code GER} for Xetra.
     */
    private String exchange;
    private String exchDisp;
    private String quoteType;
    private String typeDisp;
    private String sector;
    private String industry;
    /**
     * {@code false} for hits without market data, e.g. private companies.
     */
    private Boolean isYahooFinance;
}
