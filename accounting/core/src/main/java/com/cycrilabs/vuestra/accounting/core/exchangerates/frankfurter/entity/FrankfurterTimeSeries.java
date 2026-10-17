package com.cycrilabs.vuestra.accounting.core.exchangerates.frankfurter.entity;

import java.math.BigDecimal;
import java.util.Map;

import jakarta.json.bind.annotation.JsonbProperty;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Time series of the Frankfurter API: {@code 1 base = rate currency} per day and currency.
 */
@Getter
@Setter
@NoArgsConstructor
public class FrankfurterTimeSeries {
    private BigDecimal amount;
    private String base;
    @JsonbProperty("start_date")
    private String startDate;
    @JsonbProperty("end_date")
    private String endDate;
    /**
     * Rates per ISO date and currency.
     */
    private Map<String, Map<String, BigDecimal>> rates = Map.of();
}
