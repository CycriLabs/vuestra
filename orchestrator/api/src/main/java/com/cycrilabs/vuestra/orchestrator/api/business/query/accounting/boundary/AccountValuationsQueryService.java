package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconcileAccountDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconciliationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface AccountValuationsQueryService {
    ListDTO<ValuationDTO> read(final UUID accountId) throws DataNotFoundException;

    ReconciliationDTO previewReconciliation(final UUID accountId,
            final ReconcileAccountDTO payload) throws DataNotFoundException;
}
