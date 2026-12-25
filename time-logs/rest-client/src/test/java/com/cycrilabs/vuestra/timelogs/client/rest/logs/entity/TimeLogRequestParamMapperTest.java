package com.cycrilabs.vuestra.timelogs.client.rest.logs.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.jax.rs.ext.list.SortQueryParamDTO;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogRequestDTO;

class TimeLogRequestParamMapperTest {
    private static final Instant START = Instant.parse("2026-11-02T08:00:00Z");

    @Test
    void shouldMapFilters() {
        final TimeLogRequestParamsDTO params = new TimeLogRequestParamsDTO();
        params.setUserId("alice");
        params.setBusinessIdentifier("ISSUE-1");
        params.setBusinessType("ISSUE");
        params.setBusinessModule("PROJECTS");
        params.setStartTime(START);
        params.setEndTime(START.plus(Duration.ofHours(8)));

        final TimeLogRequestDTO request = TimeLogRequestParamMapper.toRequest(params);

        assertEquals("alice", request.getUserId());
        assertEquals("ISSUE-1", request.getBusinessIdentifier());
        assertEquals("ISSUE", request.getBusinessType());
        assertEquals("PROJECTS", request.getBusinessModule());
        assertEquals(START, request.getStartTime());
        assertEquals(START.plus(Duration.ofHours(8)), request.getEndTime());
    }

    @Test
    void shouldMapPagingAndSorting() {
        final TimeLogRequestParamsDTO params = new TimeLogRequestParamsDTO();
        params.setTop(Integer.valueOf(10));
        params.setSkip(Integer.valueOf(20));
        params.setSort(List.of(SortQueryParamDTO.fromString("startTime,desc")));

        final TimeLogRequestDTO request = TimeLogRequestParamMapper.toRequest(params);

        assertEquals(Integer.valueOf(10), request.getTop());
        assertEquals(Integer.valueOf(20), request.getSkip());
        assertEquals("startTime", request.getSort().get(0).getField());
        assertEquals(SortOrder.DESC, request.getSort().get(0).getOrder());
    }

    @Test
    void shouldMapMissingParamsToAnUnfilteredRequest() {
        final TimeLogRequestDTO request = TimeLogRequestParamMapper.toRequest(null);

        assertNull(request.getUserId());
        assertNull(request.getBusinessIdentifier());
        assertNull(request.getStartTime());
    }
}
