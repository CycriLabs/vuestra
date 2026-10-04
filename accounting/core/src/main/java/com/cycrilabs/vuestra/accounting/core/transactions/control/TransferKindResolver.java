package com.cycrilabs.vuestra.accounting.core.transactions.control;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountType;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;

/**
 * Determines the kind of the transactions of a transfer. The inflow leg is always a
 * {@link TransactionKind#FUNDS_MOVEMENT}; the kind of the outflow leg depends on the destination
 * account.
 */
public final class TransferKindResolver {
    private TransferKindResolver() {
    }

    /**
     * Returns the kind of the outflow leg of a transfer into the given destination account.
     *
     * @param destination the type of the account receiving the money
     * @return {@link TransactionKind#LOAN_PAYMENT} for loans, {@link TransactionKind#CC_PAYMENT}
     *         for other liabilities, {@link TransactionKind#FUNDS_MOVEMENT} otherwise
     */
    public static TransactionKind resolveOutflowKind(final AccountType destination) {
        if (destination == AccountType.LOAN) {
            return TransactionKind.LOAN_PAYMENT;
        }
        if (destination.isLiability()) {
            return TransactionKind.CC_PAYMENT;
        }
        return TransactionKind.FUNDS_MOVEMENT;
    }
}
