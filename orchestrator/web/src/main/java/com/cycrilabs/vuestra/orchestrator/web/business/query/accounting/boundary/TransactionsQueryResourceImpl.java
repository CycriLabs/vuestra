package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionTotalsDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.entity.TransactionsFilterParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.entity.TransactionsFilterParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.TransactionsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.TransactionsQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class TransactionsQueryResourceImpl implements TransactionsQueryResource {
    private final TransactionsQueryService service;

    @Override
    public ListDTO<TransactionDTO> read(final TransactionsFilterParamDTO filterParams) {
        return service.read(TransactionsFilterParamMapper.toFilter(filterParams));
    }

    @Override
    public TransactionTotalsDTO totals(final TransactionsFilterParamDTO filterParams) {
        try {
            return service.totals(TransactionsFilterParamMapper.toFilter(filterParams));
        } catch (final MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
