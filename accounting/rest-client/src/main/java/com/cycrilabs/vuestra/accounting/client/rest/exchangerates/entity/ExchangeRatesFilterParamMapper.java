package com.cycrilabs.vuestra.accounting.client.rest.exchangerates.entity;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRatesFilterDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;

/**
 * Maps the query parameters of an exchange-rate list request
 * ({@link ExchangeRatesFilterParamDTO}) to the service level filter
 * ({@link ExchangeRatesFilterDTO}).
 */
public final class ExchangeRatesFilterParamMapper {
    private ExchangeRatesFilterParamMapper() {
    }

    /**
     * Maps the paging, sorting and filter parameters to a new {@link ExchangeRatesFilterDTO}.
     *
     * @param requestParams the query parameters of the exchange-rate list request
     * @return the mapped filter
     */
    public static ExchangeRatesFilterDTO toFilter(final ExchangeRatesFilterParamDTO requestParams) {
        if (requestParams == null) {
            return ExchangeRatesFilterDTO.builder().build();
        }
        return ListRequestParamMapper.apply(ExchangeRatesFilterDTO.builder(), requestParams)
                .fromCurrency(requestParams.getFromCurrency())
                .toCurrency(requestParams.getToCurrency())
                .date(requestParams.getDate())
                .startDate(requestParams.getStartDate())
                .endDate(requestParams.getEndDate())
                .source(requestParams.getSource())
                .build();
    }
}
