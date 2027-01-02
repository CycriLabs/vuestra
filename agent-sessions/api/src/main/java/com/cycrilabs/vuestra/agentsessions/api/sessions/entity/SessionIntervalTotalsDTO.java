package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

/**
 * The totals of the sessions that started in a day or week.
 */
@Getter
@Setter
public class SessionIntervalTotalsDTO extends SessionTotalsDTO {
    /**
     * The first day of the interval; for a week its Monday, also if that is before the period.
     */
    private LocalDate start;
}
