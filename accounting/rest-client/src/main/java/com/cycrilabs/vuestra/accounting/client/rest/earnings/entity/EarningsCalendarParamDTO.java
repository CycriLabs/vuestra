package com.cycrilabs.vuestra.accounting.client.rest.earnings.entity;

import java.time.LocalDate;

import jakarta.ws.rs.QueryParam;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarFilterDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsScope;

@Getter
@Setter
@NoArgsConstructor
public class EarningsCalendarParamDTO {
    /**
     * First announcement day, included; three months before today if not given.
     */
    @QueryParam("from")
    private LocalDate from;
    /**
     * Last announcement day, included; three months after today if not given.
     */
    @QueryParam("to")
    private LocalDate to;
    /**
     * {@code ALL} (default), {@code WATCHED} or {@code OWNED}.
     */
    @QueryParam("scope")
    private EarningsScope scope;

    public EarningsCalendarFilterDTO toFilter() {
        return EarningsCalendarFilterDTO.builder()
                .from(from)
                .to(to)
                .scope(scope)
                .build();
    }
}
