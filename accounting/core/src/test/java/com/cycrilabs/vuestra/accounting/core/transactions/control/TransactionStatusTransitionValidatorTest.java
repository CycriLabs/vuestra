package com.cycrilabs.vuestra.accounting.core.transactions.control;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidStatusTransitionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.TransactionItem;

class TransactionStatusTransitionValidatorTest {
    private final TransactionStatusTransitionValidator validator =
            new TransactionStatusTransitionValidator();

    @ParameterizedTest
    @EnumSource(value = TransactionStatus.class, names = { "FINAL", "DISCARD" })
    void onlyDraftsCanBecomeFinal(final TransactionStatus current) {
        assertThatThrownBy(() -> validator.validateTransition(transaction(current, "-10.00"),
                TransactionStatus.FINAL))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessageEndingWith(current + " -> FINAL");
    }

    @Test
    void balancedDraftsCanBecomeFinal() {
        assertThatCode(() -> validator.validateTransition(
                transaction(TransactionStatus.DRAFT, "-10.00"), TransactionStatus.FINAL))
                .doesNotThrowAnyException();
    }

    @Test
    void unbalancedDraftsCanOnlyBeDiscarded() {
        final Transaction transaction = transaction(TransactionStatus.DRAFT, "-9.00");

        assertThatThrownBy(
                () -> validator.validateTransition(transaction, TransactionStatus.FINAL))
                .isInstanceOf(InvalidTransactionException.class);
        assertThatCode(() -> validator.validateTransition(transaction, TransactionStatus.DISCARD))
                .doesNotThrowAnyException();
    }

    private static Transaction transaction(final TransactionStatus status,
            final String itemAmount) {
        final TransactionItem item = new TransactionItem();
        item.setAmount(new BigDecimal(itemAmount));
        final Transaction transaction = new Transaction();
        transaction.setStatus(status);
        transaction.setAmount(new BigDecimal("-10.00"));
        transaction.setItems(List.of(item));
        return transaction;
    }
}
