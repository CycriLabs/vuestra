package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionTotalsDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.TransactionsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class TransactionsQueryServiceImpl implements TransactionsQueryService {
    private final AccountAccess accountAccess;
    private final TransactionsService service;

    @Override
    public ListDTO<TransactionDTO> read(final TransactionsFilterDTO filterParams) {
        return service.read(filterParams, accountAccess.context());
    }

    @Override
    public TransactionTotalsDTO totals(final TransactionsFilterDTO filterParams) {
        return service.totals(filterParams, accountAccess.context());
    }
}
