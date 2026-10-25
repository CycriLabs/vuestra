package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ServiceUnavailableException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityIconDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.client.rest.investments.entity.PeriodParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.investments.entity.SecuritiesFilterParamDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.SecuritiesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.SecuritiesQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class SecuritiesQueryResourceImpl implements SecuritiesQueryResource {
    private final SecuritiesQueryService service;

    @Override
    public ListDTO<SecurityDTO> read(final SecuritiesFilterParamDTO filter) {
        return service.read(filter.getSearch());
    }

    @Override
    public SecurityDTO read(final UUID id) {
        try {
            return service.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public SecurityIconDTO readIcon(final UUID id) {
        try {
            return service.readIcon(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ListDTO<SecurityPriceDTO> readPrices(final UUID id, final PeriodParamDTO period) {
        try {
            return service.readPrices(id, period.getStartDate(), period.getEndDate());
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public SecurityPriceSyncDTO readPriceSync() {
        try {
            return service.readPriceSync();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public SecurityFundamentalsDTO readFundamentals(final UUID id) {
        try {
            return service.readFundamentals(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final MarketDataUnavailableException e) {
            throw new ServiceUnavailableException(e.getMessage());
        }
    }
}
