package com.cycrilabs.vuestra.accounting.core.transfers.control;

import static com.cycrilabs.vuestra.accounting.core.transfers.control.TransferFixtures.CHECKING;
import static com.cycrilabs.vuestra.accounting.core.transfers.control.TransferFixtures.CREDIT_CARD;
import static com.cycrilabs.vuestra.accounting.core.transfers.control.TransferFixtures.SAVINGS;
import static com.cycrilabs.vuestra.accounting.core.transfers.control.TransferFixtures.transaction;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.transfers.control.TransferMatcher.Match;
import com.cycrilabs.vuestra.accounting.core.transfers.control.TransferMatcher.Pair;

class TransferMatcherTest {
    private static final LocalDate DAY = LocalDate.of(2026, 3, 2);

    @Test
    void matchesOppositeAmountsOnDifferentAccounts() {
        final Transaction outflow = transaction(CHECKING, "-500", "EUR", DAY);
        final Transaction inflow = transaction(SAVINGS, "500", "EUR", DAY.plusDays(1));
        final Transaction unrelated = transaction(SAVINGS, "499", "EUR", DAY);

        assertThat(TransferMatcher.match(List.of(unrelated, inflow, outflow), Set.of(), 4))
                .containsExactly(new Match(outflow, inflow));
    }

    @Test
    void prefersTheClosestDateAndUsesEveryTransactionOnce() {
        final Transaction first = transaction(CHECKING, "-500", "EUR", DAY);
        final Transaction second = transaction(CHECKING, "-500", "EUR", DAY.plusDays(3));
        final Transaction close = transaction(SAVINGS, "500", "EUR", DAY.plusDays(1));
        final Transaction later = transaction(CREDIT_CARD, "500", "EUR", DAY.plusDays(3));

        assertThat(TransferMatcher.match(List.of(later, close, second, first), Set.of(), 4))
                .containsExactly(new Match(first, close), new Match(second, later));
    }

    @Test
    void ignoresSameAccountOtherCurrencyAndDistantDates() {
        final Transaction outflow = transaction(CHECKING, "-500", "EUR", DAY);

        assertThat(TransferMatcher.match(List.of(outflow,
                transaction(CHECKING, "500", "EUR", DAY),
                transaction(SAVINGS, "500", "USD", DAY),
                transaction(SAVINGS, "500", "EUR", DAY.plusDays(5))), Set.of(), 4)).isEmpty();
    }

    @Test
    void skipsRejectedPairs() {
        final Transaction outflow = transaction(CHECKING, "-500", "EUR", DAY);
        final Transaction rejected = transaction(SAVINGS, "500", "EUR", DAY);
        final Transaction other = transaction(CREDIT_CARD, "500", "EUR", DAY.plusDays(2));

        assertThat(TransferMatcher.match(List.of(outflow, rejected, other),
                Set.of(new Pair(outflow.getId(), rejected.getId())), 4))
                .containsExactly(new Match(outflow, other));
    }
}
