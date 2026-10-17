package com.cycrilabs.vuestra.accounting.core.exchangerates.frankfurter.entity;

import java.math.BigDecimal;
import java.util.Map;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Latest rates of the Frankfurter API: {@code 1 base = rate currency} of the latest published day.
 */
@Getter
@Setter
@NoArgsConstructor
public class FrankfurterLatestRates {
    private BigDecimal amount;
    private String base;
    /**
     * ISO date of the rates.
     */
    private String date;
    private Map<String, BigDecimal> rates = Map.of();
}
