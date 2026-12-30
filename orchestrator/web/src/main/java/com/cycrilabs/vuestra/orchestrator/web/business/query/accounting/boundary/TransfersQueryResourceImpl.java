package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransfersFilterDTO;
import com.cycrilabs.vuestra.accounting.client.rest.transfers.entity.TransfersFilterParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.TransfersQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.TransfersQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class TransfersQueryResourceImpl implements TransfersQueryResource {
    private final TransfersQueryService service;

    @Override
    public ListDTO<TransferDTO> read(final TransfersFilterParamDTO filterParams) {
        return service.read(
                ListRequestParamMapper.apply(TransfersFilterDTO.builder(), filterParams)
                        .status(filterParams.getStatus())
                        .transactionId(filterParams.getTransactionId())
                        .build());
    }

    @Override
    public TransferDTO read(final UUID id) {
        try {
            return service.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
