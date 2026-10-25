package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportFilterDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.IncomeStatementDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthFilterDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.ReportFilterDTO;

public interface ReportsQueryService {
    IncomeStatementDTO incomeStatement(@Valid final ReportFilterDTO filter);

    NetWorthDTO netWorth(@Valid final NetWorthFilterDTO filter);

    DividendReportDTO dividends(@Valid final DividendReportFilterDTO filter);
}
