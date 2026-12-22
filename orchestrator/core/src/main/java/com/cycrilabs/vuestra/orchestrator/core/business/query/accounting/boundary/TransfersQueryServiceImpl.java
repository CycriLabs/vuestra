package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transfers.boundary.TransfersService;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransfersFilterDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.TransfersQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class TransfersQueryServiceImpl implements TransfersQueryService {
    private final AccountAccess accountAccess;
    private final TransfersService service;

    @Override
    public ListDTO<TransferDTO> read(final TransfersFilterDTO filter) {
        return service.read(filter, accountAccess.context());
    }

    @Override
    public TransferDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id, accountAccess.context());
    }
}
