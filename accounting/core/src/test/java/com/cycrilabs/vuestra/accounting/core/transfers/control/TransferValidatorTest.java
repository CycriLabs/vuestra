package com.cycrilabs.vuestra.accounting.core.transfers.control;

import static com.cycrilabs.vuestra.accounting.core.transfers.control.TransferFixtures.CHECKING;
import static com.cycrilabs.vuestra.accounting.core.transfers.control.TransferFixtures.SAVINGS;
import static com.cycrilabs.vuestra.accounting.core.transfers.control.TransferFixtures.transaction;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.InvalidTransferException;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;

class TransferValidatorTest {
    private static final LocalDate DAY = LocalDate.of(2026, 3, 2);

    @Test
    void acceptsOppositeAmountsOnDifferentAccounts() {
        assertThatCode(() -> TransferValidator.validate(
                transaction(CHECKING, "-1000", "EUR", DAY),
                transaction(SAVINGS, "1000.0000", "EUR", DAY.plusDays(4)), 4))
                .doesNotThrowAnyException();
    }

    @Test
    void acceptsDifferentAmountsAcrossCurrencies() {
        assertThatCode(() -> TransferValidator.validate(
                transaction(CHECKING, "-1000", "EUR", DAY),
                transaction(SAVINGS, "1080", "USD", DAY), 4))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsSameAccount() {
        assertInvalid(transaction(CHECKING, "-10", "EUR", DAY),
                transaction(CHECKING, "10", "EUR", DAY));
    }

    @Test
    void rejectsWrongDirections() {
        assertInvalid(transaction(CHECKING, "10", "EUR", DAY),
                transaction(SAVINGS, "-10", "EUR", DAY));
        assertInvalid(transaction(CHECKING, "-10", "EUR", DAY),
                transaction(SAVINGS, "-10", "EUR", DAY));
        assertInvalid(transaction(CHECKING, "-10", "USD", DAY),
                transaction(SAVINGS, "-9", "EUR", DAY));
    }

    @Test
    void rejectsDifferentAmountsInSameCurrency() {
        assertInvalid(transaction(CHECKING, "-10", "EUR", DAY),
                transaction(SAVINGS, "9.99", "EUR", DAY));
    }

    @Test
    void rejectsDatesTooFarApart() {
        assertInvalid(transaction(CHECKING, "-10", "EUR", DAY),
                transaction(SAVINGS, "10", "EUR", DAY.minusDays(5)));
    }

    @Test
    void rejectsNonFinalTransactions() {
        final Transaction draft = transaction(SAVINGS, "10", "EUR", DAY);
        draft.setStatus(TransactionStatus.DRAFT);
        assertInvalid(transaction(CHECKING, "-10", "EUR", DAY), draft);
    }

    private static void assertInvalid(final Transaction outflow, final Transaction inflow) {
        assertThatThrownBy(() -> TransferValidator.validate(outflow, inflow, 4))
                .isInstanceOf(InvalidTransferException.class);
    }
}
