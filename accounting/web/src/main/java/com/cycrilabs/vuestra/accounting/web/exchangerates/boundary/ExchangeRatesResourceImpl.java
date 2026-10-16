package com.cycrilabs.vuestra.accounting.web.exchangerates.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRateSyncService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRatesService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncInProgressException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncUnavailableException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.InvalidExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.accounting.client.rest.exchangerates.boundary.ExchangeRatesResource;
import com.cycrilabs.vuestra.accounting.client.rest.exchangerates.entity.ExchangeRatesFilterParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.exchangerates.entity.ExchangeRatesFilterParamMapper;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ExchangeRatesResourceImpl implements ExchangeRatesResource {
    private final ExchangeRatesService controller;
    private final ExchangeRateSyncService syncController;

    @Override
    public ExchangeRateDTO set(final SetExchangeRateDTO payload,
            final ExecutionParamDTO executionParams) {
        try {
            return controller.set(payload);
        } catch (final InvalidExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ListDTO<ExchangeRateDTO> read(final ExchangeRatesFilterParamDTO filter) {
        try {
            return controller.read(ExchangeRatesFilterParamMapper.toFilter(filter));
        } catch (final InvalidExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ExchangeRateSyncDTO synchronize(final SyncExchangeRatesDTO payload,
            final ExecutionParamDTO executionParams) {
        try {
            return syncController.synchronize(payload);
        } catch (final InvalidExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        } catch (final ExchangeRateSyncUnavailableException
                       | ExchangeRateSyncInProgressException e) {
            throw new ServiceUnavailableException(e.getMessage());
        }
    }

    @Override
    public ExchangeRateSyncDTO readSync() {
        try {
            return syncController.read();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public ExchangeRateDTO read(final UUID id) {
        try {
            return controller.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response delete(final UUID id, final ExecutionParamDTO executionParams) {
        try {
            controller.delete(id);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
