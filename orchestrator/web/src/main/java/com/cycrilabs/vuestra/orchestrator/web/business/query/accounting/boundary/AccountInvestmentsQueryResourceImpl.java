package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.PortfolioDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.AccountInvestmentsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.AccountInvestmentsQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountInvestmentsQueryResourceImpl implements AccountInvestmentsQueryResource {
    private final AccountInvestmentsQueryService service;

    @Override
    public ListDTO<TradeDTO> readTrades(final UUID accountId) {
        try {
            return service.readTrades(accountId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public PortfolioDTO portfolio(final UUID accountId) {
        try {
            return service.portfolio(accountId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
