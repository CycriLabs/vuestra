package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.entity;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Query parameters of the statistics of agent sessions: the filters of the list, of which
 * {@code startedFrom} and {@code startedTo} are required, and how to divide the period. Paging and
 * sort have no effect.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class AgentSessionStatisticsRequestParamDTO extends AgentSessionsRequestParamDTO {
    /**
     * {@code DAY} (default) or {@code WEEK}, which starts on Monday. A text, as an unknown value of
     * an enum would be answered with 404.
     */
    @QueryParam("interval")
    private String interval;
    /**
     * IANA time zone of the days and weeks, e.g. {@code Europe/Berlin}; {@code UTC} by default.
     */
    @QueryParam("timeZone")
    private String timeZone;
}
