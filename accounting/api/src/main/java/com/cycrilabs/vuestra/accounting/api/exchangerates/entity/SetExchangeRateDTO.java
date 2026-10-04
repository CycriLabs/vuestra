package com.cycrilabs.vuestra.accounting.api.exchangerates.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.validation.constraints.IsoCurrency;

/**
 * Sets the exchange rate of a currency pair at a date; an existing rate of that day is replaced.
 */
@Getter
@Setter
@NoArgsConstructor
public class SetExchangeRateDTO {
    @NotNull
    @IsoCurrency
    private String fromCurrency;
    @NotNull
    @IsoCurrency
    private String toCurrency;
    @NotNull
    private LocalDate date;
    /**
     * Amount of {@link #toCurrency} for one unit of {@link #fromCurrency}.
     */
    @NotNull
    @Positive
    private BigDecimal rate;
}
