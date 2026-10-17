package com.cycrilabs.vuestra.accounting.client.rest.exchangerates.entity;

import java.time.LocalDate;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSource;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.validation.constraints.IsoCurrency;

/**
 * Query parameters of the exchange-rate list; all given filters must match. The dates (ISO 8601,
 * e.g. {@code 2026-10-16}) filter the date a rate is valid from. Sortable with {@code $sort} by
 * {@code fromCurrency}, {@code toCurrency}, {@code date}, {@code rate} and {@code source};
 * without a sort, rates are sorted by currency pair and date.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class ExchangeRatesFilterParamDTO extends ListRequestParamDTO {
    @QueryParam("fromCurrency")
    @IsoCurrency
    private String fromCurrency;
    @QueryParam("toCurrency")
    @IsoCurrency
    private String toCurrency;
    /**
     * Only rates of exactly this date.
     */
    @QueryParam("date")
    private LocalDate date;
    /**
     * Only rates of this date or later.
     */
    @QueryParam("startDate")
    private LocalDate startDate;
    /**
     * Only rates of this date or earlier.
     */
    @QueryParam("endDate")
    private LocalDate endDate;
    @QueryParam("source")
    private ExchangeRateSource source;
}
