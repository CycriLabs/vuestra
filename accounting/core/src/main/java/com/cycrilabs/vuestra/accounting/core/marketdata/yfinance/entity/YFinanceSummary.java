package com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity;

/**
 * Key figures and current price of a symbol from a single Yahoo Finance quote summary.
 */
public record YFinanceSummary(YFinanceInfo info, YFinancePrice price) {
}
