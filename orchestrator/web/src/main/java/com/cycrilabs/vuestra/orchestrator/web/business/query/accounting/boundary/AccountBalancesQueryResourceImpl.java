package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.accounting.client.rest.shared.entity.DataFilterParamDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.AccountBalancesQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class AccountBalancesQueryResourceImpl implements AccountBalancesQueryResource {
    private final AccountBalancesQueryResource service;

    @Override
    public ListDTO<DataPointDTO> read(final UUID accountId,
            final DataFilterParamDTO filterParams) {
        return service.read(accountId, filterParams);
    }
}
