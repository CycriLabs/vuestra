package com.cycrilabs.vuestra.accounting.client.rest.transactions.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.SortQueryParamDTO;
import com.cycrilabs.vuestra.service.api.common.SortOrder;

class TransactionsFilterParamMapperTest {
    private static final LocalDateTime START = LocalDateTime.of(2026, 10, 1, 0, 0);

    @Test
    void shouldMapFilters() {
        final TransactionsFilterParamDTO params = new TransactionsFilterParamDTO();
        params.setDescription("rent");
        params.setStartDate(START);
        params.setEndDate(START.plusMonths(1));
        params.setStatus(Set.of(TransactionStatus.FINAL));
        params.setCategory(Set.of("housing"));

        final TransactionsFilterDTO filter = TransactionsFilterParamMapper.toFilter(params);

        assertEquals("rent", filter.getDescription());
        assertEquals(START, filter.getStartDate());
        assertEquals(START.plusMonths(1), filter.getEndDate());
        assertEquals(Set.of(TransactionStatus.FINAL), filter.getStatus());
        assertEquals(Set.of("housing"), filter.getCategory());
    }

    @Test
    void shouldMapPagingAndSorting() {
        final TransactionsFilterParamDTO params = new TransactionsFilterParamDTO();
        params.setTop(Integer.valueOf(25));
        params.setSkip(Integer.valueOf(50));
        params.setSort(List.of(SortQueryParamDTO.fromString("date,desc")));

        final TransactionsFilterDTO filter = TransactionsFilterParamMapper.toFilter(params);

        assertEquals(Integer.valueOf(25), filter.getTop());
        assertEquals(Integer.valueOf(50), filter.getSkip());
        assertEquals("date", filter.getSort().get(0).getField());
        assertEquals(SortOrder.DESC, filter.getSort().get(0).getOrder());
    }

    @Test
    void shouldMapMissingParamsToAnUnfilteredRequest() {
        final TransactionsFilterDTO filter = TransactionsFilterParamMapper.toFilter(null);

        assertNull(filter.getDescription());
        assertNull(filter.getStatus());
        assertNull(filter.getStartDate());
    }
}
