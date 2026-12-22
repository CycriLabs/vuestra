package com.cycrilabs.vuestra.accounting.core.balances.entity;

import java.math.BigDecimal;

/**
 * Balance of an account today. It is read from the daily balances and not stored, because it also
 * changes without a new entry, e.g. when the day of an entry dated in the future arrives.
 *
 * @param balance the total balance
 * @param cashBalance the cash part of the balance
 */
public record CurrentBalance(BigDecimal balance, BigDecimal cashBalance) {
    /**
     * Balance of an account without entries up to today.
     */
    public static final CurrentBalance ZERO =
            new CurrentBalance(BigDecimal.ZERO, BigDecimal.ZERO);

    public static CurrentBalance of(final Balance balance) {
        return new CurrentBalance(balance.getBalance(), balance.getCashBalance());
    }
}
