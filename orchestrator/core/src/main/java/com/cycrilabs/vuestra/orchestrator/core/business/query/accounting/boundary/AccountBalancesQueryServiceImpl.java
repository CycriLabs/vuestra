package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.boundary.AccountBalancesService;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.DataFilterDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.AccountBalancesQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountBalancesQueryServiceImpl implements AccountBalancesQueryService {
    private final AccountAccess accountAccess;
    private final AccountBalancesService service;

    @Override
    public ListDTO<DataPointDTO> read(final UUID accountId, final DataFilterDTO filterParams)
            throws DataNotFoundException {
        accountAccess.requireAccount(accountId, Permission.READ);
        return service.read(accountId, filterParams);
    }
}
