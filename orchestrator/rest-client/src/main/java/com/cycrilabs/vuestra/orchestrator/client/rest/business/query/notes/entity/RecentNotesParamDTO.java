package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.notes.entity;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Paging parameters for the recently visited notes; returns 20 notes by default.
 */
@Getter
@Setter
@NoArgsConstructor
public class RecentNotesParamDTO {
    @QueryParam("$top")
    @DefaultValue("20")
    @Positive
    private Integer top = Integer.valueOf(20);

    @QueryParam("$skip")
    @DefaultValue("0")
    @PositiveOrZero
    private Integer skip = Integer.valueOf(0);
}
