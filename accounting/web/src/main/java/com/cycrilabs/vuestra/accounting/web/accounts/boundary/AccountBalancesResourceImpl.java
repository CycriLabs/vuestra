package com.cycrilabs.vuestra.accounting.web.accounts.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.boundary.AccountBalancesService;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.DataFilterDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.accounting.client.rest.accounts.boundary.AccountBalancesResource;
import com.cycrilabs.vuestra.accounting.client.rest.shared.entity.DataFilterParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountBalancesResourceImpl implements AccountBalancesResource {
    private final AccountBalancesService controller;

    @Override
    public ListDTO<DataPointDTO> read(final UUID accountId,
            final DataFilterParamDTO filterParams) {
        try {
            return controller.read(accountId, DataFilterDTO.builder()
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
