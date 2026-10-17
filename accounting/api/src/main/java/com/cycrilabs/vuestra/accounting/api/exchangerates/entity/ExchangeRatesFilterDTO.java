package com.cycrilabs.vuestra.accounting.api.exchangerates.entity;

import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

/**
 * Filters exchange rates; all given filters must match. The dates filter the date a rate is valid
 * from.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class ExchangeRatesFilterDTO extends PageRequestDTO {
    /**
     * Fields the rates can be sorted by. Without a sort, rates are sorted by currency pair and
     * date.
     */
    public static final String SORT_FROM_CURRENCY = "fromCurrency";
    public static final String SORT_TO_CURRENCY = "toCurrency";
    public static final String SORT_DATE = "date";
    public static final String SORT_RATE = "rate";
    public static final String SORT_SOURCE = "source";

    private String fromCurrency;
    private String toCurrency;
    /**
     * Only rates of exactly this date.
     */
    private LocalDate date;
    /**
     * Only rates of this date or later.
     */
    private LocalDate startDate;
    /**
     * Only rates of this date or earlier.
     */
    private LocalDate endDate;
    private ExchangeRateSource source;
}
