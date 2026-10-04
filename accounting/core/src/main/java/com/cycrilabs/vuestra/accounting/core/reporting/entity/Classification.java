package com.cycrilabs.vuestra.accounting.core.reporting.entity;

/**
 * Result of the {@link com.cycrilabs.vuestra.accounting.core.reporting.control.FinancialClassification
 * classification} of an entry.
 *
 * @param flowType the financial meaning of the entry
 * @param includedInReports whether the entry counts in income statements and spending reports
 * @param includedInBudget whether the entry counts as budget actual
 */
public record Classification(FlowType flowType, boolean includedInReports,
                             boolean includedInBudget) {
    public static final Classification NONE = new Classification(FlowType.NONE, false, false);

    public boolean isIncome() {
        return flowType == FlowType.INCOME;
    }

    public boolean isExpense() {
        return flowType == FlowType.EXPENSE;
    }
}
