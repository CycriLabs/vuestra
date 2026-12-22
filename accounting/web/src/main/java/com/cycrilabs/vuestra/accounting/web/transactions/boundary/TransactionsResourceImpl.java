package com.cycrilabs.vuestra.accounting.web.transactions.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidStatusTransitionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionTotalsDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.boundary.TransactionsResource;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.entity.TransactionsFilterParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.entity.TransactionsFilterParamMapper;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class TransactionsResourceImpl implements TransactionsResource {
    /**
     * The standalone resources know nothing about the user's person and organizations, so they
     * only see accounts visible to all authenticated users; the platform uses the orchestrator.
     */
    private static final AccessContext ACCESS_CONTEXT = AccessContext.of(null, List.of());
    private final TransactionsService controller;

    @Override
    public ListDTO<TransactionDTO> readAll(final TransactionsFilterParamDTO filterParams) {
        return controller.read(TransactionsFilterParamMapper.toFilter(filterParams),
                ACCESS_CONTEXT);
    }

    @Override
    public TransactionTotalsDTO totals(final TransactionsFilterParamDTO filterParams) {
        try {
            return controller.totals(TransactionsFilterParamMapper.toFilter(filterParams),
                    ACCESS_CONTEXT);
        } catch (final MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public TransactionDTO read(final UUID id) {
        try {
            return controller.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response apply(final UUID id, final ExecutionParamDTO executionParams) {
        try {
            controller.apply(id);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidStatusTransitionException | InvalidTransactionException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public Response update(final UUID id, final UpdateTransactionDTO payload) {
        try {
            controller.update(id, payload);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidStatusTransitionException | InvalidTransactionException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
