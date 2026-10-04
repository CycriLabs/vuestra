package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.reports.entity.IncomeStatementDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthDTO;
import com.cycrilabs.vuestra.accounting.client.rest.reports.entity.ReportParamDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ReportsQueryResource {
    /**
     * Income and expenses of a period by category, merchant, account and tag.
     */
    @GET
    @Path("income-statement")
    IncomeStatementDTO incomeStatement(@BeanParam @Valid final ReportParamDTO params);

    /**
     * Assets, liabilities and net worth over time.
     */
    @GET
    @Path("net-worth")
    NetWorthDTO netWorth(@BeanParam @Valid final ReportParamDTO params);
}
