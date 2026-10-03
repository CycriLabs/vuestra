package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.DataFilterDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.accounting.client.rest.shared.entity.DataFilterParamDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.AccountBalancesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.AccountBalancesQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountBalancesQueryResourceImpl implements AccountBalancesQueryResource {
    private final AccountBalancesQueryService service;

    @Override
    public ListDTO<DataPointDTO> read(final UUID accountId, final DataFilterParamDTO filterParams) {
        try {
            return service.read(accountId, DataFilterDTO.builder()
                    .startDate(filterParams.getStartDate())
                    .endDate(filterParams.getEndDate())
                    .desiredDataPoints(filterParams.getDesiredDataPoints())
                    .build());
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
