package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.reports.boundary.ReportsService;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportFilterDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.IncomeStatementDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthFilterDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.ReportFilterDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.ReportsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;

@RequiredArgsConstructor
@RequestScoped
public class ReportsQueryServiceImpl implements ReportsQueryService {
    private final AccountAccess accountAccess;
    private final ReportsService service;

    @Override
    public IncomeStatementDTO incomeStatement(final ReportFilterDTO filter) {
        return service.incomeStatement(filter, accountAccess.context());
    }

    @Override
    public NetWorthDTO netWorth(final NetWorthFilterDTO filter) {
        return service.netWorth(filter, accountAccess.context());
    }

    @Override
    public DividendReportDTO dividends(final DividendReportFilterDTO filter) {
        return service.dividends(filter, accountAccess.context());
    }
}
