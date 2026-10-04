package com.cycrilabs.vuestra.accounting.api.transactions.entity;

/**
 * Specifies the financial meaning of a transaction. Together with the sign of the amount, the
 * kind decides whether a transaction counts as income or expense and whether it is included in
 * budgets.
 */
public enum TransactionKind {
    /**
     * Regular income or expense; included in budgets.
     */
    STANDARD,
    /**
     * Money moved between own accounts, e.g. from checking to savings. Neither income nor
     * expense. The inflow leg of every transfer has this kind.
     */
    FUNDS_MOVEMENT,
    /**
     * Payment of a credit card bill (outflow leg). Not an expense, because the purchases with
     * the credit card are already counted as expenses.
     */
    CC_PAYMENT,
    /**
     * Payment of a loan installment (outflow leg). Counted as an expense and included in
     * budgets.
     */
    LOAN_PAYMENT,
    /**
     * Exceptional income or expense, e.g. moving costs. Counted as income or expense, but not
     * included in budgets.
     */
    ONE_TIME,
    /**
     * Fee, e.g. a one-time account opening fee or an annual account fee. Counted as expense
     * (or as income if refunded) and included in budgets.
     */
    FEE,
    /**
     * Interest earned for lending money, e.g. on a savings account, or paid on an overdraft.
     * Counted as income or expense and included in budgets.
     */
    INTEREST
}
