package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.access.boundary.AccountAccessService;
import com.cycrilabs.vuestra.accounting.api.accounts.boundary.AccountsService;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.AccountsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.access.Principals;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountsQueryServiceImpl implements AccountsQueryService {
    private final AccountAccess accountAccess;
    private final AccountAccessService accountAccessService;
    private final Principals principals;
    private final AccountsService service;

    @Override
    public ListDTO<AccountDTO> read(final PageRequestDTO listRequestParamDTO) {
        return service.read(listRequestParamDTO, accountAccess.context());
    }

    @Override
    public AccountDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id, accountAccess.context());
    }

    @Override
    public AccessDTO readAccess(final UUID id) throws DataNotFoundException {
        return principals.resolve(accountAccessService.readAccess(id, accountAccess.context()));
    }
}
