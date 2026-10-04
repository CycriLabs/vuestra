package com.cycrilabs.vuestra.accounting.core.reporting.entity;

/**
 * Financial meaning of an entry in reports.
 */
public enum FlowType {
    /**
     * Money earned, e.g. a salary.
     */
    INCOME,
    /**
     * Money spent, e.g. groceries or a loan installment.
     */
    EXPENSE,
    /**
     * Money moved between own accounts; neither income nor expense.
     */
    TRANSFER,
    /**
     * Change of an account value without cash flow, e.g. a property valuation.
     */
    VALUATION,
    /**
     * Exchange of cash for securities or vice versa within an investment account.
     */
    TRADE,
    /**
     * Entry that is not (yet) effective, e.g. a draft or discarded transaction.
     */
    NONE
}
