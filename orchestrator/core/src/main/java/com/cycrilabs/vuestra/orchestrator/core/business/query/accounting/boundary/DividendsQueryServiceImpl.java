package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.boundary.DividendSyncService;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.DividendsQueryService;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class DividendsQueryServiceImpl implements DividendsQueryService {
    private final DividendSyncService syncService;

    @Override
    public DividendSyncDTO readSync() throws DataNotFoundException {
        return syncService.read();
    }
}
