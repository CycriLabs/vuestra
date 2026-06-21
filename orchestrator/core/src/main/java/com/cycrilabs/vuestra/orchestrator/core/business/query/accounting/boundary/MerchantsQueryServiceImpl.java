package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.merchants.boundary.MerchantsService;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.MerchantDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.MerchantsQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class MerchantsQueryServiceImpl implements MerchantsQueryService {
    private final MerchantsService service;

    @Override
    public ListDTO<MerchantDTO> read(final PageRequestDTO listRequestParam) {
        return service.read(listRequestParam);
    }

    @Override
    public MerchantDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id);
    }
}
