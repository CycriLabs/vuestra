package com.cycrilabs.vuestra.accounting.client.rest.reports.entity;

import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportFilterDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.NetWorthFilterDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.ReportFilterDTO;

/**
 * Maps the query parameters of reports to the filters of the reports service.
 */
public final class ReportParamMapper {
    private ReportParamMapper() {
    }

    public static ReportFilterDTO toReportFilter(final ReportParamDTO params) {
        return ReportFilterDTO.builder()
                .startDate(params.getStartDate())
                .endDate(params.getEndDate())
                .currency(params.getCurrency())
                .build();
    }

    public static DividendReportFilterDTO toDividendReportFilter(
            final DividendReportParamDTO params) {
        return DividendReportFilterDTO.builder()
                .year(params.getYear())
                .currency(params.getCurrency())
                .build();
    }

    public static NetWorthFilterDTO toNetWorthFilter(final ReportParamDTO params) {
        return NetWorthFilterDTO.builder()
                .startDate(params.getStartDate())
                .endDate(params.getEndDate())
                .currency(params.getCurrency())
                .interval(params.getInterval())
                .build();
    }
}
