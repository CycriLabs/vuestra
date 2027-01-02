package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * The totals of the sessions with the same role, repository or model.
 */
@Getter
@Setter
public class SessionGroupTotalsDTO extends SessionTotalsDTO {
    /**
     * The common value; {@code null} for the sessions without one.
     */
    private String value;
}
