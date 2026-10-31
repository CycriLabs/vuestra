package com.cycrilabs.vuestra.accounting.api.transactions.entity;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Debit and credit of all transactions matching a filter, regardless of paging. Both amounts are
 * positive totals in the {@link #currency}; every transaction is converted with the exchange rate
 * of its date.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionTotalsDTO {
    private String currency;
    /**
     * Sum of the outgoing (negative) amounts.
     */
    private BigDecimal debit;
    /**
     * Sum of the incoming (positive) amounts.
     */
    private BigDecimal credit;
}
