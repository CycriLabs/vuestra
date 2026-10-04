package com.cycrilabs.vuestra.accounting.client.rest.exchangerates.entity;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class ExchangeRatesFilterParamDTO extends ListRequestParamDTO {
    @QueryParam("fromCurrency")
    private String fromCurrency;
    @QueryParam("toCurrency")
    private String toCurrency;
}
