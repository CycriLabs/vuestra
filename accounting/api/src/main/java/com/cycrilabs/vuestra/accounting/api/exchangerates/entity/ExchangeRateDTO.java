package com.cycrilabs.vuestra.accounting.api.exchangerates.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Exchange rate valid from its date on until the next rate of the same currency pair:
 * {@code 1 fromCurrency = rate toCurrency}.
 */
@Getter
@Setter
@NoArgsConstructor
public class ExchangeRateDTO extends BaseDTO {
    private UUID id;
    private String fromCurrency;
    private String toCurrency;
    private LocalDate date;
    private BigDecimal rate;
    /**
     * Read only: whether the rate is maintained manually or by the synchronization.
     */
    private ExchangeRateSource source;
}
