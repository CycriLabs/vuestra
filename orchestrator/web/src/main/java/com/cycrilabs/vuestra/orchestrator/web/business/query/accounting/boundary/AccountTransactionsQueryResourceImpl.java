package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.client.rest.shared.entity.DataFilterParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.entity.TransactionsFilterParamDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.AccountTransactionsQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class AccountTransactionsQueryResourceImpl implements AccountTransactionsQueryResource {
    private final AccountTransactionsQueryResource service;

    @Override
    public ListDTO<TransactionDTO> read(final UUID accountId,
            final TransactionsFilterParamDTO filterParams) {
        return service.read(accountId, filterParams);
    }

    @Override
    public ListDTO<DataPointDTO> readData(final UUID accountId,
            final DataFilterParamDTO filterParams) {
        return service.readData(accountId, filterParams);
    }
}
