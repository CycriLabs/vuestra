package com.cycrilabs.vuestra.accounting.api.exchangerates.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class ExchangeRatesFilterDTO extends PageRequestDTO {
    private String fromCurrency;
    private String toCurrency;
}
