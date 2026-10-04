package com.cycrilabs.vuestra.accounting.api.shared.entity;

import java.math.BigDecimal;

/**
 * Single source of truth for the sign convention of amounts in the accounting domain.
 * <ul>
 *     <li><b>Entry amounts</b> (transactions, transfer legs): a <b>negative</b> amount is an
 *     <b>outflow</b> from the account, a <b>positive</b> amount is an <b>inflow</b> into the
 *     account. A salary is {@code +4000}, rent is {@code -1200}.</li>
 *     <li><b>Asset account balances</b>: positive means the account holder owns the money,
 *     negative means the account is overdrawn.</li>
 *     <li><b>Liability account balances</b>: positive means the account holder owes the money,
 *     negative means the institution owes the account holder.</li>
 * </ul>
 */
public final class MoneyDirection {
    private MoneyDirection() {
    }

    public static boolean isInflow(final BigDecimal amount) {
        return amount.signum() > 0;
    }

    public static boolean isOutflow(final BigDecimal amount) {
        return amount.signum() < 0;
    }

    public static boolean isInflow(final Money money) {
        return isInflow(money.amount());
    }

    public static boolean isOutflow(final Money money) {
        return isOutflow(money.amount());
    }
}
