package com.cycrilabs.vuestra.accounting.core.transfers.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;

final class TransferFixtures {
    static final Account CHECKING = account();
    static final Account SAVINGS = account();
    static final Account CREDIT_CARD = account();

    private TransferFixtures() {
    }

    private static Account account() {
        final Account account = new Account();
        account.setId(UUID.randomUUID());
        return account;
    }

    static Transaction transaction(final Account account, final String amount,
            final String currency, final LocalDate date) {
        final Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setAccount(account);
        transaction.setAccountId(account.getId());
        transaction.setAmount(new BigDecimal(amount));
        transaction.setCurrency(currency);
        transaction.setDate(date);
        transaction.setStatus(TransactionStatus.FINAL);
        transaction.setKind(TransactionKind.STANDARD);
        return transaction;
    }
}
