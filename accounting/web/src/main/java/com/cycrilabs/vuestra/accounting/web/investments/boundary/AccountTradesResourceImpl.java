package com.cycrilabs.vuestra.accounting.web.investments.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.investments.boundary.TradesService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateTradeDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.InvalidInvestmentException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.PortfolioDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.accounting.client.rest.investments.boundary.AccountTradesResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountTradesResourceImpl implements AccountTradesResource {
    private final TradesService controller;

    @Override
    public TradeDTO create(final UUID accountId, final CreateTradeDTO payload) {
        try {
            return controller.create(accountId, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidInvestmentException | MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ListDTO<TradeDTO> read(final UUID accountId) {
        try {
            return controller.read(accountId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response delete(final UUID id) {
        try {
            controller.delete(id);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidInvestmentException | MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public PortfolioDTO portfolio(final UUID accountId) {
        try {
            return controller.portfolio(accountId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
