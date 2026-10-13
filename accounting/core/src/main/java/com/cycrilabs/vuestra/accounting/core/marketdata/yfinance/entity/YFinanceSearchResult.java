package com.cycrilabs.vuestra.accounting.core.marketdata.yfinance.entity;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class YFinanceSearchResult {
    private List<YFinanceQuote> quotes = List.of();
}
