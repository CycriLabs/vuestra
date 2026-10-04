package com.cycrilabs.vuestra.accounting.api.budgets.entity;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Historical monthly amounts of a category (or of the total income or spending) that can serve
 * as orientation for a budget. Only complete months with ledger data are considered;
 * {@link #months} tells how many.
 */
@Getter
@Setter
@NoArgsConstructor
public class BudgetSuggestionDTO {
    /**
     * Root expense category; {@code null} for the totals.
     */
    private UUID categoryId;
    private String name;
    /**
     * Number of months the figures are based on (at most 12).
     */
    private int months;
    private BigDecimal average3Months;
    private BigDecimal median3Months;
    private BigDecimal average6Months;
    private BigDecimal median6Months;
    private BigDecimal average12Months;
    private BigDecimal median12Months;
}
