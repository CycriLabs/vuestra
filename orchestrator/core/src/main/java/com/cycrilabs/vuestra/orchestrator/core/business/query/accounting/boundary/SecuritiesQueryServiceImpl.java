package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecuritiesService;
import com.cycrilabs.vuestra.accounting.api.investments.boundary.SecurityPriceSyncService;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityIconDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.boundary.MarketDataService;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.SecuritiesQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class SecuritiesQueryServiceImpl implements SecuritiesQueryService {
    private final SecuritiesService service;
    private final MarketDataService marketData;
    private final SecurityPriceSyncService priceSync;

    @Override
    public ListDTO<SecurityDTO> read(final String search) {
        return service.read(search);
    }

    @Override
    public SecurityDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id);
    }

    @Override
    public SecurityIconDTO readIcon(final UUID id) throws DataNotFoundException {
        return service.readIcon(id);
    }

    @Override
    public ListDTO<SecurityPriceDTO> readPrices(final UUID id, final LocalDate startDate,
            final LocalDate endDate) throws DataNotFoundException {
        return service.readPrices(id, startDate, endDate);
    }

    @Override
    public SecurityFundamentalsDTO readFundamentals(final UUID id) throws DataNotFoundException {
        return marketData.readFundamentals(id);
    }

    @Override
    public SecurityPriceSyncDTO readPriceSync() throws DataNotFoundException {
        return priceSync.read();
    }
}
