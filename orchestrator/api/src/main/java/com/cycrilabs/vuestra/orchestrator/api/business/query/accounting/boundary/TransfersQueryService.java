package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransferDTO;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.TransfersFilterDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface TransfersQueryService {
    ListDTO<TransferDTO> read(@Valid final TransfersFilterDTO filter);

    TransferDTO read(final UUID id) throws DataNotFoundException;
}
