package com.cycrilabs.vuestra.accounting.client.rest.reports.entity;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.reports.entity.ReportInterval;
import com.cycrilabs.vuestra.validation.constraints.IsoCurrency;

@Getter
@Setter
@NoArgsConstructor
public class ReportParamDTO {
    @NotNull
    @QueryParam("startDate")
    private LocalDate startDate;
    @NotNull
    @QueryParam("endDate")
    private LocalDate endDate;
    @IsoCurrency
    @QueryParam("currency")
    private String currency;
    /**
     * Only used by time series.
     */
    @QueryParam("interval")
    private ReportInterval interval;
}
