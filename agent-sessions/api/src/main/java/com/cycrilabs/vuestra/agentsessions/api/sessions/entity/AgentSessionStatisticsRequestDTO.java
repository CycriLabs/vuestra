package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * The sessions to summarize, with the filters of the list, and how to divide them over time. The
 * period from {@code startedFrom} to {@code startedTo} is required; paging and sort have no effect.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class AgentSessionStatisticsRequestDTO extends AgentSessionsRequestDTO {
    /**
     * Name of a {@link StatisticsInterval}; {@code DAY} if missing.
     */
    private String interval;
    /**
     * IANA time zone of the days and weeks; {@code UTC} if missing.
     */
    private String timeZone;
}
