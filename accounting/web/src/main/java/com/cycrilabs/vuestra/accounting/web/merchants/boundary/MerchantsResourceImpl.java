package com.cycrilabs.vuestra.accounting.web.merchants.boundary;

import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.merchants.boundary.MerchantsService;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.CreateMerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.MerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.UpdateMerchantDTO;
import com.cycrilabs.vuestra.accounting.client.rest.merchants.boundary.MerchantsResource;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class MerchantsResourceImpl implements MerchantsResource {
    private final MerchantsService controller;

    @Override
    public MerchantDTO create(final CreateMerchantDTO payload) {
        return controller.create(payload);
    }

    @Override
    public ListDTO<MerchantDTO> read(final ListRequestParamDTO listRequestParam) {
        return controller.read(PageRequestDTO.builder()
                .top(listRequestParam.getTop())
                .skip(listRequestParam.getSkip())
                .sort(listRequestParam.getSort()
                        .stream()
                        .map(sort -> SortRequestDTO.builder()
                                .field(sort.getField())
                                .order(sort.getOrder())
                                .build())
                        .collect(Collectors.toSet()))
                .build());
    }

    @Override
    public MerchantDTO read(final UUID id) {
        try {
            return controller.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response update(final UUID id, final UpdateMerchantDTO payload) {
        try {
            controller.update(id, payload);
            return Response.noContent().build();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
