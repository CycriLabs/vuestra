package com.cycrilabs.vuestra.accounting.api.reports.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dividends of a year per month in the {@link #currency}: received dividends of past months and
 * the forecast of the current and future months. Received dividends are the final dividend
 * trades of all investment accounts, excluded ones ignored, converted with the exchange rate of
 * their date.
 */
@Getter
@Setter
@NoArgsConstructor
public class DividendReportDTO {
    private int year;
    private String currency;
    /**
     * Years with data: from the year of the first holding or dividend of any investment account
     * to the last year of the forecast; {@code null} if there is no data at all.
     */
    private YearRangeDTO availableYears;
    /**
     * The twelve months of the year in order.
     */
    private List<DividendMonthDTO> months = new ArrayList<>();
    private DividendTotalDTO total;
    /**
     * Received and expected payments of the year, ordered by payment date.
     */
    private List<DividendPaymentDTO> payments = new ArrayList<>();
    /**
     * Securities held today without any stored dividend event; their dividends are missing in
     * the forecast.
     */
    private List<DividendSecurityDTO> securitiesWithoutData = new ArrayList<>();
    /**
     * Latest successful dividend synchronization of any security; {@code null} if never.
     */
    private LocalDateTime lastSyncAt;
}
