package com.cycrilabs.vuestra.accounting.client.rest.exchangerates.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSource;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRatesFilterDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.SortQueryParamDTO;
import com.cycrilabs.vuestra.service.api.common.SortOrder;

class ExchangeRatesFilterParamMapperTest {
    private static final LocalDate DAY = LocalDate.of(2026, 10, 16);

    @Test
    void shouldMapFilters() {
        final ExchangeRatesFilterParamDTO params = new ExchangeRatesFilterParamDTO();
        params.setFromCurrency("EUR");
        params.setToCurrency("USD");
        params.setDate(DAY);
        params.setStartDate(DAY.minusDays(7));
        params.setEndDate(DAY);
        params.setSource(ExchangeRateSource.MANUAL);

        final ExchangeRatesFilterDTO filter = ExchangeRatesFilterParamMapper.toFilter(params);

        assertEquals("EUR", filter.getFromCurrency());
        assertEquals("USD", filter.getToCurrency());
        assertEquals(DAY, filter.getDate());
        assertEquals(DAY.minusDays(7), filter.getStartDate());
        assertEquals(DAY, filter.getEndDate());
        assertEquals(ExchangeRateSource.MANUAL, filter.getSource());
    }

    @Test
    void shouldMapPagingAndSorting() {
        final ExchangeRatesFilterParamDTO params = new ExchangeRatesFilterParamDTO();
        params.setTop(Integer.valueOf(25));
        params.setSkip(Integer.valueOf(50));
        params.setSort(List.of(SortQueryParamDTO.fromString("date,desc")));

        final ExchangeRatesFilterDTO filter = ExchangeRatesFilterParamMapper.toFilter(params);

        assertEquals(Integer.valueOf(25), filter.getTop());
        assertEquals(Integer.valueOf(50), filter.getSkip());
        assertEquals(1, filter.getSort().size());
        assertEquals("date", filter.getSort().get(0).getField());
        assertEquals(SortOrder.DESC, filter.getSort().get(0).getOrder());
    }

    @Test
    void shouldMapMissingParamsToAnUnfilteredRequest() {
        final ExchangeRatesFilterDTO filter = ExchangeRatesFilterParamMapper.toFilter(null);

        assertNull(filter.getFromCurrency());
        assertNull(filter.getStartDate());
        assertEquals(Integer.valueOf(100), filter.getTop());
    }
}
