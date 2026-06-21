package com.cycrilabs.vuestra.accounting.web.transactions.boundary;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.DataFilterDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsDataService;
import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterDTO;
import com.cycrilabs.vuestra.accounting.client.rest.shared.entity.DataFilterParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.boundary.AccountTransactionsResource;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.entity.TransactionsFilterParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountTransactionsResourceImpl implements AccountTransactionsResource {
    private final TransactionsService controller;
    private final TransactionsDataService dataController;

    @Override
    public TransactionDTO create(final UUID accountId, final CreateTransactionDTO payload) {
        try {
            return controller.create(accountId, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidTransactionException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ListDTO<TransactionDTO> readAll(final UUID accountId,
            final TransactionsFilterParamDTO filterParams) {
        return controller.read(accountId, TransactionsFilterDTO.builder()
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
    public Response createBulk(final UUID accountId, final List<CreateTransactionDTO> payload) {
        controller.createBulk(accountId, payload);
        return Response.noContent().build();
    }

    @Override
    public ListDTO<DataPointDTO> readData(final UUID accountId,
            final DataFilterParamDTO filterParams) {
        try {
            return dataController.readData(accountId, DataFilterDTO.builder()
                    .startDate(filterParams.getStartDate())
                    .endDate(filterParams.getEndDate())
                    .desiredDataPoints(filterParams.getDesiredDataPoints())
                    .build()
            );
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
