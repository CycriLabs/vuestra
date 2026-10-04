package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconcileAccountDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconciliationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.accounting.client.rest.valuations.entity.ReconciliationParamDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.AccountValuationsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.AccountValuationsQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountValuationsQueryResourceImpl implements AccountValuationsQueryResource {
    private final AccountValuationsQueryService service;

    @Override
    public ListDTO<ValuationDTO> read(final UUID accountId) {
        try {
            return service.read(accountId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public ReconciliationDTO previewReconciliation(final UUID accountId,
            final ReconciliationParamDTO params) {
        final ReconcileAccountDTO payload = new ReconcileAccountDTO();
        payload.setDate(params.getDate());
        payload.setBalance(params.getBalance());
        try {
            return service.previewReconciliation(accountId, payload);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }
}
