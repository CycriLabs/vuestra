package com.cycrilabs.vuestra.accounting.api.reports.boundary;

import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportFilterDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.IncomeStatementDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthFilterDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.ReportFilterDTO;

public interface ReportsService {
    IncomeStatementDTO incomeStatement(ReportFilterDTO filter);

    NetWorthDTO netWorth(NetWorthFilterDTO filter);

    /**
     * Dividends of a year per month: received dividends and the forecast from the held
     * securities and their stored dividend data; the dividend data provider is never called.
     *
     * @throws com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException
     *         if an amount cannot be converted to the currency of the report
     */
    DividendReportDTO dividends(DividendReportFilterDTO filter);
}
