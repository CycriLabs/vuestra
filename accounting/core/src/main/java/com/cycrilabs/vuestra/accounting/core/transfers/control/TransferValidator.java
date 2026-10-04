package com.cycrilabs.vuestra.accounting.core.transfers.control;

import java.time.temporal.ChronoUnit;

import com.cycrilabs.vuestra.accounting.api.shared.entity.MoneyDirection;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.InvalidTransferException;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;

/**
 * Validates that two transactions can form a transfer:
 * <ul>
 *     <li>both transactions are final,</li>
 *     <li>they belong to different accounts,</li>
 *     <li>the outflow is negative and the inflow positive (see {@link MoneyDirection}),</li>
 *     <li>in the same currency, the amounts cancel each other out exactly; in different
 *     currencies, only the signs are checked because the amounts differ by the exchange
 *     rate,</li>
 *     <li>their dates are at most the given number of days apart.</li>
 * </ul>
 */
public final class TransferValidator {
    private TransferValidator() {
    }

    /**
     * @throws InvalidTransferException if the transactions cannot form a transfer
     */
    public static void validate(final Transaction outflow, final Transaction inflow,
            final int maxDateDifferenceDays) {
        if (outflow.getStatus() != TransactionStatus.FINAL
                || inflow.getStatus() != TransactionStatus.FINAL) {
            throw new InvalidTransferException("Only final transactions can form a transfer");
        }
        if (outflow.getAccount().getId().equals(inflow.getAccount().getId())) {
            throw new InvalidTransferException(
                    "The transactions of a transfer must belong to different accounts");
        }
        if (!MoneyDirection.isOutflow(outflow.getAmount())
                || !MoneyDirection.isInflow(inflow.getAmount())) {
            throw new InvalidTransferException(
                    "The outflow must have a negative and the inflow a positive amount");
        }
        if (outflow.getCurrency().equals(inflow.getCurrency())
                && outflow.getAmount().add(inflow.getAmount()).signum() != 0) {
            throw new InvalidTransferException(
                    "The amounts of a transfer in the same currency must match");
        }
        if (Math.abs(ChronoUnit.DAYS.between(outflow.getDate(), inflow.getDate()))
                > maxDateDifferenceDays) {
            throw new InvalidTransferException(
                    "The dates of a transfer must be at most " + maxDateDifferenceDays
                            + " days apart");
        }
    }
}
