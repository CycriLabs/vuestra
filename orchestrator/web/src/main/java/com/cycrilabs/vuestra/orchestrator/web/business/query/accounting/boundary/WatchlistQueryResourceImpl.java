package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.WatchlistQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.WatchlistQueryResource;

@RequiredArgsConstructor
@RequestScoped
public class WatchlistQueryResourceImpl implements WatchlistQueryResource {
    private final WatchlistQueryService service;

    @Override
    public WatchlistDTO read() {
        return service.read();
    }
}
