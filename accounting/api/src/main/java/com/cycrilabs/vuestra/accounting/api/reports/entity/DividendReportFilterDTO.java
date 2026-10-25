package com.cycrilabs.vuestra.accounting.api.reports.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.validation.constraints.IsoCurrency;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DividendReportFilterDTO {
    /**
     * Year of the report; the current year if not provided.
     */
    private Integer year;
    /**
     * Currency of the report; the configured reporting currency if not provided.
     */
    @IsoCurrency
    private String currency;
}
