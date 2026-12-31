package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.io.OutputStream;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.DataFilterDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsDataService;
import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.AccountTransactionsQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.entity.TransactionReceiptDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.TransactionReceiptsController;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountTransactionsQueryServiceImpl implements AccountTransactionsQueryService {
    private final AccountAccess accountAccess;
    private final TransactionsService service;
    private final TransactionsDataService dataService;
    private final TransactionReceiptsController receiptsController;

    @Override
    public ListDTO<TransactionDTO> read(final UUID accountId,
            final TransactionsFilterDTO filterParams) {
        accountAccess.requireAccount(accountId, Permission.READ);
        return service.read(accountId, filterParams);
    }

    @Override
    public ListDTO<DataPointDTO> readData(final UUID accountId, final DataFilterDTO filterParams)
            throws DataNotFoundException {
        accountAccess.requireAccount(accountId, Permission.READ);
        return dataService.readData(accountId, filterParams);
    }

    @Override
    public ListDTO<TransactionReceiptDTO> readReceipts(final UUID accountId,
            final UUID transactionId) {
        return receiptsController.list(accountId, transactionId);
    }

    @Override
    public TransactionReceiptDTO readReceipt(final UUID accountId, final UUID transactionId,
            final UUID attachmentId) throws DataNotFoundException {
        return receiptsController.read(accountId, transactionId, attachmentId);
    }

    @Override
    public void writeReceipt(final UUID accountId, final UUID transactionId,
            final UUID attachmentId, final OutputStream outputStream)
            throws DataNotFoundException {
        receiptsController.stream(accountId, transactionId, attachmentId, outputStream);
    }
}
