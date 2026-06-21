package com.cycrilabs.vuestra.accounting.web.transactions.boundary;

import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidStatusTransitionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransferTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.boundary.TransactionsResource;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.entity.TransactionsFilterParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class TransactionsResourceImpl implements TransactionsResource {
    private final TransactionsService controller;

    @Override
    public ListDTO<TransactionDTO> readAll(final TransactionsFilterParamDTO filterParams) {
        return controller.read(TransactionsFilterDTO.builder()
                .startDate(filterParams.getStartDate())
                .endDate(filterParams.getEndDate())
                .category(filterParams.getCategory())
                .description(filterParams.getDescription())
                .status(filterParams.getStatus())
                .top(filterParams.getTop())
                .skip(filterParams.getSkip())
                .sort(filterParams.getSort()
                        .stream()
                        .map(sort -> SortRequestDTO.builder()
                                .field(sort.getField())
                                .order(sort.getOrder())
                                .build())
                        .collect(Collectors.toSet()))
                .build());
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
    public Response transfer(final TransferTransactionDTO transferTransaction) {
        try {
            controller.transfer(transferTransaction);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidTransactionException e) {
            throw new BadRequestException(e.getMessage());
        }
        return Response.noContent().build();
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
