package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.DataFilterDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterDTO;
import com.cycrilabs.vuestra.accounting.client.rest.shared.entity.DataFilterParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transactions.entity.TransactionsFilterParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.AccountTransactionsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.AccountTransactionsQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountTransactionsQueryResourceImpl implements AccountTransactionsQueryResource {
    private final AccountTransactionsQueryService service;

    @Override
    public ListDTO<TransactionDTO> read(final UUID accountId,
            final TransactionsFilterParamDTO filterParams) {
        return service.read(accountId, ListRequestParamMapper.apply(
                        TransactionsFilterDTO.builder(), filterParams)
                .description(filterParams.getDescription())
                .startDate(filterParams.getStartDate())
                .endDate(filterParams.getEndDate())
                .status(filterParams.getStatus())
                .category(filterParams.getCategory())
                .build());
    }

    @Override
    public ListDTO<DataPointDTO> readData(final UUID accountId,
            final DataFilterParamDTO filterParams) {
        try {
            return service.readData(accountId, DataFilterDTO.builder()
                    .startDate(filterParams.getStartDate())
                    .endDate(filterParams.getEndDate())
                    .desiredDataPoints(filterParams.getDesiredDataPoints())
                    .build());
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
