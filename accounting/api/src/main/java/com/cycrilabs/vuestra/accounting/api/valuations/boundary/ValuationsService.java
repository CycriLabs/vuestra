package com.cycrilabs.vuestra.accounting.api.valuations.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.valuations.entity.CreateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconcileAccountDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconciliationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.UpdateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ValuationsService {
    ValuationDTO create(UUID accountId, CreateValuationDTO payload) throws DataNotFoundException;

    ListDTO<ValuationDTO> read(UUID accountId) throws DataNotFoundException;

    ValuationDTO readOne(UUID id) throws DataNotFoundException;

    void update(UUID id, UpdateValuationDTO payload) throws DataNotFoundException;

    /**
     * Deletes a valuation; the opening balance of an account cannot be deleted.
     */
    void delete(UUID id) throws DataNotFoundException;

    /**
     * Compares the calculated balance of the account at the given date with the given balance
     * without changing anything.
     */
    ReconciliationDTO previewReconciliation(UUID accountId, ReconcileAccountDTO payload)
            throws DataNotFoundException;

    /**
     * Confirms the given balance by storing it as a {@code RECONCILIATION} valuation, so that
     * the calculated balance matches the actual balance from that date on.
     */
    ReconciliationDTO reconcile(UUID accountId, ReconcileAccountDTO payload)
            throws DataNotFoundException;
}
