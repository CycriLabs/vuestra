package com.cycrilabs.vuestra.accounting.web.exchangerates.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.boundary.ExchangeRatesService;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRatesFilterDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.InvalidExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.client.rest.exchangerates.boundary.ExchangeRatesResource;
import com.cycrilabs.vuestra.accounting.client.rest.exchangerates.entity.ExchangeRatesFilterParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ExchangeRatesResourceImpl implements ExchangeRatesResource {
    private final ExchangeRatesService controller;

    @Override
    public ExchangeRateDTO set(final SetExchangeRateDTO payload) {
        try {
            return controller.set(payload);
        } catch (final InvalidExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public ListDTO<ExchangeRateDTO> read(final ExchangeRatesFilterParamDTO filter) {
        return controller.read(
                ListRequestParamMapper.apply(ExchangeRatesFilterDTO.builder(), filter)
                        .fromCurrency(filter.getFromCurrency())
                        .toCurrency(filter.getToCurrency())
                        .build());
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
    public Response delete(final UUID id) {
        try {
            controller.delete(id);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
