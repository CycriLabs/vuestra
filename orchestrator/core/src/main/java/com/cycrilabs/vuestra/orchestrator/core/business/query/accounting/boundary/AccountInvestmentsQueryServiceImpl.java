package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.TradesService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.PortfolioDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.AccountInvestmentsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountInvestmentsQueryServiceImpl implements AccountInvestmentsQueryService {
    private final AccountAccess accountAccess;
    private final TradesService service;

    @Override
    public ListDTO<TradeDTO> readTrades(final UUID accountId) throws DataNotFoundException {
        accountAccess.requireAccount(accountId, Permission.READ);
        return service.read(accountId);
    }

    @Override
    public PortfolioDTO portfolio(final UUID accountId) throws DataNotFoundException {
        accountAccess.requireAccount(accountId, Permission.READ);
        return service.portfolio(accountId);
    }
}
