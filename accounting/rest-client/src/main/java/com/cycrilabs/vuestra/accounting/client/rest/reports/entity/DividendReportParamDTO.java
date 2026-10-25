package com.cycrilabs.vuestra.accounting.client.rest.reports.entity;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.validation.constraints.IsoCurrency;

@Getter
@Setter
@NoArgsConstructor
public class DividendReportParamDTO {
    /**
     * Year of the report; the current year if not provided.
     */
    @Min(1900)
    @Max(9999)
    @QueryParam("year")
    private Integer year;
    /**
     * Currency of the report; the configured reporting currency if not provided.
     */
    @IsoCurrency
    @QueryParam("currency")
    private String currency;
}
