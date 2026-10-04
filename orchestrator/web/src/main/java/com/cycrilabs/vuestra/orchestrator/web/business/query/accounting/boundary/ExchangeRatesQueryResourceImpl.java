package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRatesFilterDTO;
import com.cycrilabs.vuestra.accounting.client.rest.exchangerates.entity.ExchangeRatesFilterParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.ExchangeRatesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.ExchangeRatesQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ExchangeRatesQueryResourceImpl implements ExchangeRatesQueryResource {
    private final ExchangeRatesQueryService service;

    @Override
    public ListDTO<ExchangeRateDTO> read(final ExchangeRatesFilterParamDTO filter) {
        return service.read(ListRequestParamMapper.apply(ExchangeRatesFilterDTO.builder(), filter)
                .fromCurrency(filter.getFromCurrency())
                .toCurrency(filter.getToCurrency())
                .build());
    }

    @Override
    public ExchangeRateDTO read(final UUID id) {
        try {
            return service.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
