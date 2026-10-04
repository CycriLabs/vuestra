package com.cycrilabs.vuestra.accounting.api.reports.entity;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.validation.constraints.IsoCurrency;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class ReportFilterDTO {
    /**
     * First day of the period (inclusive).
     */
    @NotNull
    private LocalDate startDate;
    /**
     * Last day of the period (inclusive).
     */
    @NotNull
    private LocalDate endDate;
    /**
     * Currency of the report; the configured reporting currency if not provided.
     */
    @IsoCurrency
    private String currency;
}
