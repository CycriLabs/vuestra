package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.IncomeStatementDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthDTO;
import com.cycrilabs.vuestra.accounting.client.rest.reports.entity.DividendReportParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.reports.entity.ReportParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.reports.entity.ReportParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.ReportsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.ReportsQueryResource;

@RequiredArgsConstructor
@RequestScoped
public class ReportsQueryResourceImpl implements ReportsQueryResource {
    private final ReportsQueryService service;

    @Override
    public IncomeStatementDTO incomeStatement(final ReportParamDTO params) {
        try {
            return service.incomeStatement(ReportParamMapper.toReportFilter(params));
        } catch (final MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public NetWorthDTO netWorth(final ReportParamDTO params) {
        try {
            return service.netWorth(ReportParamMapper.toNetWorthFilter(params));
        } catch (final MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public DividendReportDTO dividends(final DividendReportParamDTO params) {
        try {
            return service.dividends(ReportParamMapper.toDividendReportFilter(params));
        } catch (final MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
