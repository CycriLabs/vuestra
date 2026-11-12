package com.cycrilabs.vuestra.accounting.client.rest.shared.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.DataFilterDTO;

class DataFilterParamMapperTest {
    private static final LocalDateTime START = LocalDateTime.of(2026, 1, 1, 0, 0);

    @Test
    void shouldMapTimeRangeAndDataPoints() {
        final DataFilterParamDTO params = new DataFilterParamDTO();
        params.setStartDate(START);
        params.setEndDate(START.plusYears(1));
        params.setDesiredDataPoints(Integer.valueOf(12));

        final DataFilterDTO filter = DataFilterParamMapper.toFilter(params);

        assertEquals(START, filter.getStartDate());
        assertEquals(START.plusYears(1), filter.getEndDate());
        assertEquals(Integer.valueOf(12), filter.getDesiredDataPoints());
    }

    @Test
    void shouldMapMissingParamsToAnUnfilteredRequest() {
        final DataFilterDTO filter = DataFilterParamMapper.toFilter(null);

        assertNull(filter.getStartDate());
        assertNull(filter.getDesiredDataPoints());
    }
}
