package com.cycrilabs.vuestra.accounting.client.rest.reports.boundary;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.IncomeStatementDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthDTO;
import com.cycrilabs.vuestra.accounting.client.rest.reports.entity.DividendReportParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.reports.entity.ReportParamDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ReportsResource {
    @GET
    @Path("income-statement")
    IncomeStatementDTO incomeStatement(@BeanParam @Valid final ReportParamDTO params);

    @GET
    @Path("net-worth")
    NetWorthDTO netWorth(@BeanParam @Valid final ReportParamDTO params);

    /**
     * Dividends of a year ({@code year}, default the current year) per month in the currency
     * ({@code currency}, default the reporting currency): received dividends of past months and
     * the forecast of the current and future months. A year without data is answered with all
     * months {@code UNAVAILABLE}; 400 if an amount cannot be converted to the currency.
     */
    @GET
    @Path("dividends")
    DividendReportDTO dividends(@BeanParam @Valid final DividendReportParamDTO params);
}
