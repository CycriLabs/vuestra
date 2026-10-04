package com.cycrilabs.vuestra.accounting.api.reports.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Income and expenses of a period. Only final transactions that count as income or expense count
 * (see the financial classification): transfers, valuations and excluded transactions are
 * ignored. All amounts are positive totals in the {@link #currency}; every transaction is
 * converted with the exchange rate of its date.
 */
@Getter
@Setter
@NoArgsConstructor
public class IncomeStatementDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private String currency;
    private BigDecimal income;
    private BigDecimal expense;
    /**
     * {@code income - expense}.
     */
    private BigDecimal net;
    /**
     * Share of the income that was not spent ({@code net / income}); {@code null} without
     * income.
     */
    private BigDecimal savingsRate;
    /**
     * Totals per root category with their subcategories; split transactions count with the
     * category of each item.
     */
    private List<ReportTotalDTO> categories;
    private List<ReportTotalDTO> merchants;
    private List<ReportTotalDTO> accounts;
    /**
     * Totals per tag; a transaction with several tags counts for each of them.
     */
    private List<ReportTotalDTO> tags;
}
