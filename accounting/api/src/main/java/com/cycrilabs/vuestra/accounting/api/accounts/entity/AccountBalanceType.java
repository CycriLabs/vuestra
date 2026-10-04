package com.cycrilabs.vuestra.accounting.api.accounts.entity;

/**
 * Specifies how the balance of an account changes. The balance engine uses it to tell cash flows
 * apart from valuation changes and market movements.
 */
public enum AccountBalanceType {
    /**
     * The balance changes through cash flows (transactions).
     */
    CASH,
    /**
     * The balance represents an estimated value that changes through valuations.
     */
    NON_CASH,
    /**
     * The balance consists of cash and the market value of holdings.
     */
    INVESTMENT
}
