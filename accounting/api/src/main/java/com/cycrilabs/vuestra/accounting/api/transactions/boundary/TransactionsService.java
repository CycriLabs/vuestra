package com.cycrilabs.vuestra.accounting.api.transactions.boundary;

import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionTotalsDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateDraftTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionDTO;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface TransactionsService {
    /**
     * The transactions matching the filter of all accounts the context may read.
     */
    ListDTO<TransactionDTO> read(TransactionsFilterDTO filterParams, AccessContext context);

    /**
     * Debit and credit of the transactions matching the filter of all accounts the context may
     * read, in the reporting currency.
     *
     * @throws com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException
     *         if a transaction cannot be converted into the reporting currency
     */
    TransactionTotalsDTO totals(TransactionsFilterDTO filterParams, AccessContext context);

    TransactionDTO create(UUID accountId, CreateTransactionDTO payload) throws
            DataNotFoundException;

    ListDTO<TransactionDTO> read(UUID accountId, TransactionsFilterDTO filterParams);

    void createBulk(UUID accountId, List<CreateTransactionDTO> payload);

    void update(UUID id, UpdateTransactionDTO payload) throws DataNotFoundException;

    /**
     * Corrects the date, the amount and the description of a draft, and the amounts of its items.
     *
     * @throws com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException
     *         if the transaction is not a draft, or an item is not part of it or listed twice
     */
    void updateDraft(UpdateDraftTransactionDTO payload) throws DataNotFoundException;

    void apply(UUID id) throws DataNotFoundException;

    TransactionDTO read(UUID id) throws DataNotFoundException;
}
