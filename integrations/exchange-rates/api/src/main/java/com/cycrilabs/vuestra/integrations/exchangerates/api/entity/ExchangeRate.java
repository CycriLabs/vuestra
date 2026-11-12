package com.cycrilabs.vuestra.integrations.exchangerates.api.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Exchange rate of a currency pair at a date.
 */
@Getter
@Setter
@NoArgsConstructor
public class ExchangeRate {
    private String fromCurrency;
    private String toCurrency;
    private LocalDate date;
    /**
     * Amount of {@link #toCurrency} for one unit of {@link #fromCurrency}.
     */
    private BigDecimal rate;
}
