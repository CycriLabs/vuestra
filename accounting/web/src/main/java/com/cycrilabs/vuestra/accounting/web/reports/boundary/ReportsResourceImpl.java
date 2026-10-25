package com.cycrilabs.vuestra.accounting.web.reports.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.reports.boundary.ReportsService;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.IncomeStatementDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthDTO;
import com.cycrilabs.vuestra.accounting.client.rest.reports.boundary.ReportsResource;
import com.cycrilabs.vuestra.accounting.client.rest.reports.entity.DividendReportParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.reports.entity.ReportParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.reports.entity.ReportParamMapper;

@RequiredArgsConstructor
@RequestScoped
public class ReportsResourceImpl implements ReportsResource {
    private final ReportsService controller;

    @Override
    public IncomeStatementDTO incomeStatement(final ReportParamDTO params) {
        try {
            return controller.incomeStatement(ReportParamMapper.toReportFilter(params));
        } catch (final MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public NetWorthDTO netWorth(final ReportParamDTO params) {
        try {
            return controller.netWorth(ReportParamMapper.toNetWorthFilter(params));
        } catch (final MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public DividendReportDTO dividends(final DividendReportParamDTO params) {
        try {
            return controller.dividends(ReportParamMapper.toDividendReportFilter(params));
        } catch (final MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
