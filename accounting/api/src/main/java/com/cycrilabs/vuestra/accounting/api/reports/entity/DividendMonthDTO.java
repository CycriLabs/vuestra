package com.cycrilabs.vuestra.accounting.api.reports.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dividends of a month of the report.
 */
@Getter
@Setter
@NoArgsConstructor
public class DividendMonthDTO {
    /**
     * The month as ISO 8601 year and month, e.g. {@code 2026-09}.
     */
    private String month;
    private DividendMonthStatus status;
    /**
     * Dividends received in the month; {@code null} for future and unavailable months.
     */
    private DividendAmountDTO received;
    /**
     * Dividends expected in the rest of the month; {@code null} for past and unavailable months
     * and for months without dividend data of the held securities.
     */
    private DividendAmountDTO forecast;
}
