package com.cycrilabs.vuestra.accounting.api.reports.boundary;

import com.cycrilabs.vuestra.accounting.api.reports.entity.IncomeStatementDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthFilterDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.ReportFilterDTO;

public interface ReportsService {
    IncomeStatementDTO incomeStatement(ReportFilterDTO filter);

    NetWorthDTO netWorth(NetWorthFilterDTO filter);
}
