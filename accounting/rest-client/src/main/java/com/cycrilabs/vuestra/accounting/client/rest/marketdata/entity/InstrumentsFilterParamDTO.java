package com.cycrilabs.vuestra.accounting.client.rest.marketdata.entity;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class InstrumentsFilterParamDTO {
    /**
     * Text the market data provider searches for, e.g. a ticker, a name or an ISIN.
     */
    @QueryParam("search")
    private String search;
}
