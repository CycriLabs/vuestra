package com.cycrilabs.vuestra.accounting.api.earnings.entity;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EarningsCalendarFilterDTO {
    /**
     * First announcement day, included; three months before today if {@code null}.
     */
    private LocalDate from;
    /**
     * Last announcement day, included; three months after today if {@code null}.
     */
    private LocalDate to;
    /**
     * {@link EarningsScope#ALL} if {@code null}.
     */
    private EarningsScope scope;
}
