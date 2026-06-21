package com.cycrilabs.vuestra.accounting.core.transactions.control;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidStatusTransitionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.CheckedTransactionStatusValidator;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;

/**
 * Transaction status transition validator that validates if a transaction status transition is
 * allowed.
 */
@ApplicationScoped
public class TransactionStatusTransitionValidator {
    private static final Map<TransactionStatus, Set<TransactionStatus>> TRANSITION_RULES =
            Map.ofEntries(
                    Map.entry(TransactionStatus.DRAFT,
                            Set.of(TransactionStatus.FINAL, TransactionStatus.DISCARD)),
                    Map.entry(TransactionStatus.FINAL, Collections.emptySet()),
                    Map.entry(TransactionStatus.DISCARD, Collections.emptySet())
            );

    private static final Map<TransactionStatus, CheckedTransactionStatusValidator>
            TRANSITION_STATUS_VALIDATORS = Map.ofEntries(
            Map.entry(TransactionStatus.FINAL, TransactionValidator::validateBalance)
    );

    /**
     * Validates if the transition from the current status to the new status is allowed.
     *
     * @param transaction the transaction with the current status
     * @param status the new status
     * @throws InvalidStatusTransitionException if the transition is not allowed
     * @throws InvalidTransactionException      thrown if the target status transition is not
     *                                          allowed
     */
    public void validateTransition(final Transaction transaction, final TransactionStatus status) {
        if (status == null || transaction == null) {
            return;
        }

        if (!isValidTransition(transaction.getStatus(), status)) {
            throw new InvalidStatusTransitionException(transaction.getId(), transaction.getStatus(),
                    status);
        }

        validateTargetStatusTransition(transaction, status);
    }

    /**
     * Validates if the transition from the current status to the new status is allowed.
     *
     * @param currentStatus the current status
     * @param targetStatus the new status
     * @return true if the transition is allowed, false otherwise
     */
    private boolean isValidTransition(final TransactionStatus currentStatus,
            final TransactionStatus targetStatus) {
        final Set<TransactionStatus> allowedStatuses = TRANSITION_RULES.get(currentStatus);
        return allowedStatuses != null && allowedStatuses.contains(targetStatus);
    }

    /**
     * Validates if the target status transition is allowed.
     *
     * @param transaction the transaction
     * @param targetStatus the target status
     * @throws InvalidTransactionException if the target status transition is not allowed
     */
    private void validateTargetStatusTransition(final Transaction transaction,
            final TransactionStatus targetStatus) throws InvalidTransactionException {
        final CheckedTransactionStatusValidator validationFunction =
                TRANSITION_STATUS_VALIDATORS.get(targetStatus);
        if (validationFunction == null) {
            return;
        }

        validationFunction.accept(transaction);
    }
}
