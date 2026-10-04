package com.cycrilabs.vuestra.accounting.api.reports.entity;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Income and expenses of one group of an income statement, e.g. a category or a merchant. All
 * amounts are positive totals in the currency of the report.
 */
@Getter
@Setter
@NoArgsConstructor
public class ReportTotalDTO {
    /**
     * ID of the category, merchant, account or tag; {@code null} for entries without one, e.g.
     * uncategorized transactions.
     */
    private UUID id;
    private String name;
    private BigDecimal income;
    private BigDecimal expense;
    /**
     * Totals of the subcategories of a root category.
     */
    private List<ReportTotalDTO> children;
}
