package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

/**
 * Totals of the sessions of a period. The sums of {@link #overTime}, {@link #byRole},
 * {@link #byRepository} and {@link #byModel} are each equal to {@link #totals}. The groups with the
 * most tokens come first, then those with the most sessions, then the value.
 */
@Getter
@Setter
public class AgentSessionStatisticsDTO {
    private StatisticsInterval interval;
    /**
     * The IANA time zone of the days and weeks.
     */
    private String timeZone;
    private SessionTotalsDTO totals;
    /**
     * Every day or week of the period in order, also those without sessions.
     */
    private List<SessionIntervalTotalsDTO> overTime;
    private List<SessionGroupTotalsDTO> byRole;
    /**
     * Grouped without regard to case, in the spelling of the session started last.
     */
    private List<SessionGroupTotalsDTO> byRepository;
    private List<SessionGroupTotalsDTO> byModel;
    /**
     * The sessions with the most tokens, then the latest start; none without token numbers.
     */
    private List<TopSessionDTO> topSessions;
}
