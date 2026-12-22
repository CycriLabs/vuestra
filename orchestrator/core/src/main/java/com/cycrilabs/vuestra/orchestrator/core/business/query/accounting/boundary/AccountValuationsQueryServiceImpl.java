package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.valuations.boundary.ValuationsService;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconcileAccountDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconciliationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.AccountValuationsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AccountValuationsQueryServiceImpl implements AccountValuationsQueryService {
    private final AccountAccess accountAccess;
    private final ValuationsService service;

    @Override
    public ListDTO<ValuationDTO> read(final UUID accountId) throws DataNotFoundException {
        accountAccess.requireAccount(accountId, Permission.READ);
        return service.read(accountId);
    }

    @Override
    public ReconciliationDTO previewReconciliation(final UUID accountId,
            final ReconcileAccountDTO payload) throws DataNotFoundException {
        accountAccess.requireAccount(accountId, Permission.READ);
        return service.previewReconciliation(accountId, payload);
    }
}
