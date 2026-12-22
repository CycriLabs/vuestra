package com.cycrilabs.vuestra.accounting.api.accounts.entity;

import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class DataFilterDTO {
    /**
     * First day of the period.
     */
    private LocalDate startDate;
    /**
     * Last day of the period, included.
     */
    private LocalDate endDate;
    private Integer desiredDataPoints;
}
