package com.cycrilabs.vuestra.accounting.core.transfers.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;

class TransfersServiceImplTest {
    private static final UUID FROM = UUID.randomUUID();
    private static final UUID TO = UUID.randomUUID();

    @Test
    void transactionsOfHiddenAccountsAreMissing() {
        final TransferDTO outflowOnly =
                TransfersServiceImpl.withoutHiddenAccounts(transfer(), Set.of(FROM));
        assertThat(outflowOnly.getOutflowTransaction()).isNotNull();
        assertThat(outflowOnly.getInflowTransaction()).isNull();

        final TransferDTO inflowOnly =
                TransfersServiceImpl.withoutHiddenAccounts(transfer(), Set.of(TO));
        assertThat(inflowOnly.getOutflowTransaction()).isNull();
        assertThat(inflowOnly.getInflowTransaction()).isNotNull();
    }

    @Test
    void bothTransactionsStayIfBothAccountsAreReadable() {
        final TransferDTO transfer =
                TransfersServiceImpl.withoutHiddenAccounts(transfer(), Set.of(FROM, TO));

        assertThat(transfer.getOutflowTransaction().getAccountId()).isEqualTo(FROM);
        assertThat(transfer.getInflowTransaction().getAccountId()).isEqualTo(TO);
    }

    private static TransferDTO transfer() {
        final TransferDTO transfer = new TransferDTO();
        transfer.setOutflowTransaction(transaction(FROM));
        transfer.setInflowTransaction(transaction(TO));
        return transfer;
    }

    private static TransactionDTO transaction(final UUID accountId) {
        final TransactionDTO transaction = new TransactionDTO();
        transaction.setAccountId(accountId);
        return transaction;
    }
}
