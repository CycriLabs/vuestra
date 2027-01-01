package com.cycrilabs.vuestra.accounting.core.transactions.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateDraftTransactionDTO;
import com.cycrilabs.vuestra.accounting.core.balances.control.AccountBalanceSync;
import com.cycrilabs.vuestra.accounting.core.transactions.boundary.TransactionsRepository;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.TransactionItem;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

class TransactionsServiceImplTest {
    private static final UUID ACCOUNT_ID = UUID.randomUUID();
    private static final LocalDate DATE = LocalDate.of(2026, 3, 14);

    private final RequestExecutionContext executionContext =
            RequestExecutionContext.builder().build();
    private final RecordingBalanceSync balanceSync = new RecordingBalanceSync();

    @Test
    void validatingLeavesTheDraftUnchanged() throws DataNotFoundException {
        final Transaction draft = draft("-7.50", "-2.50");

        apply(draft, true);

        assertThat(draft.getStatus()).isEqualTo(TransactionStatus.DRAFT);
        assertThat(balanceSync.calls).isEmpty();
    }

    @Test
    void appliesTheDraftAfterValidatingIt() throws DataNotFoundException {
        final Transaction draft = draft("-7.50", "-2.50");

        apply(draft, true);
        apply(draft, false);

        assertThat(draft.getStatus()).isEqualTo(TransactionStatus.FINAL);
        assertThat(balanceSync.calls).containsExactly(new Recalculation(ACCOUNT_ID, DATE));
    }

    @Test
    void validatingRejectsItemsThatDoNotAddUp() {
        final Transaction draft = draft("-7.50", "-2.00");

        assertThatThrownBy(() -> apply(draft, true))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction amount does not match the sum of the transaction items");

        assertThat(draft.getStatus()).isEqualTo(TransactionStatus.DRAFT);
        assertThat(balanceSync.calls).isEmpty();
    }

    @Test
    void validatingACorrectionLeavesTheDraftUnchanged() throws DataNotFoundException {
        final Transaction draft = draft("-10.00");

        correctAmount(draft, true);

        assertThat(draft.getAmount()).isEqualByComparingTo("-10.00");
        assertThat(draft.getItems().getFirst().getAmount()).isEqualByComparingTo("-10.00");
    }

    @Test
    void correctsADraftWithoutRecalculatingBalances() throws DataNotFoundException {
        final Transaction draft = draft("-10.00");

        correctAmount(draft, true);
        correctAmount(draft, false);

        assertThat(draft.getAmount()).isEqualByComparingTo("-12.50");
        assertThat(draft.getItems().getFirst().getAmount()).isEqualByComparingTo("-12.50");
        assertThat(draft.getStatus()).isEqualTo(TransactionStatus.DRAFT);
        assertThat(balanceSync.calls).isEmpty();
    }

    @ParameterizedTest
    @EnumSource(value = TransactionStatus.class, names = "DRAFT", mode = EnumSource.Mode.EXCLUDE)
    void rejectsACorrectionOfOtherTransactions(final TransactionStatus status) {
        final Transaction transaction = draft("-10.00");
        transaction.setStatus(status);

        assertThatThrownBy(() -> correctAmount(transaction, false))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessageEndingWith("is not a draft.");

        assertThat(transaction.getAmount()).isEqualByComparingTo("-10.00");
        assertThat(transaction.getStatus()).isEqualTo(status);
    }

    private void apply(final Transaction transaction, final boolean validateOnly)
            throws DataNotFoundException {
        service(transaction, validateOnly).apply(transaction.getId());
    }

    private void correctAmount(final Transaction transaction, final boolean validateOnly)
            throws DataNotFoundException {
        final UpdateDraftTransactionDTO payload = new UpdateDraftTransactionDTO();
        payload.setTransactionId(transaction.getId());
        payload.setAmount(new BigDecimal("-12.50"));
        service(transaction, validateOnly).updateDraft(payload);
    }

    private TransactionsServiceImpl service(final Transaction transaction,
            final boolean validateOnly) {
        executionContext.setValidateOnly(validateOnly);
        return new TransactionsServiceImpl(null, null, null, null,
                new TransactionStatusTransitionValidator(), new SingleTransaction(transaction),
                null, executionContext, balanceSync, null, null, null);
    }

    private static Transaction draft(final String... itemAmounts) {
        final Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setAccountId(ACCOUNT_ID);
        transaction.setDate(DATE);
        transaction.setStatus(TransactionStatus.DRAFT);
        transaction.setAmount(new BigDecimal("-10.00"));
        transaction.setItems(Stream.of(itemAmounts)
                .map(amount -> {
                    final TransactionItem item = new TransactionItem();
                    item.setAmount(new BigDecimal(amount));
                    return item;
                })
                .toList());
        return transaction;
    }

    private record Recalculation(UUID accountId, LocalDate from) {
    }

    private static class RecordingBalanceSync extends AccountBalanceSync {
        private final List<Recalculation> calls = new ArrayList<>();

        @Override
        public void recalculate(final UUID accountId, final LocalDate from) {
            calls.add(new Recalculation(accountId, from));
        }
    }

    private static class SingleTransaction extends TransactionsRepository {
        private final Transaction transaction;

        SingleTransaction(final Transaction transaction) {
            super(null);
            this.transaction = transaction;
        }

        @Override
        public Transaction findById(final UUID id) {
            return transaction;
        }
    }
}
