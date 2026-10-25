package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.DividendsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.DividendsQueryResource;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class DividendsQueryResourceImpl implements DividendsQueryResource {
    private final DividendsQueryService service;

    @Override
    public DividendSyncDTO readSync() {
        try {
            return service.readSync();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
