package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.merchants.entity.MerchantDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.MerchantsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.MerchantsQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class MerchantsQueryResourceImpl implements MerchantsQueryResource {
    private final MerchantsQueryService service;

    @Override
    public ListDTO<MerchantDTO> read(final ListRequestParamDTO listRequestParam) {
        return service.read(PageRequestDTO.builder()
                // TODO
                .build());
    }

    @Override
    public MerchantDTO read(final UUID id) {
        try {
            return service.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
