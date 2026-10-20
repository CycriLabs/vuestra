package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.watchlist.boundary.WatchlistService;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.WatchlistQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class WatchlistQueryServiceImpl implements WatchlistQueryService {
    private final WatchlistService service;

    @Override
    public ListDTO<WatchlistEntryDTO> read() {
        return service.read();
    }
}
