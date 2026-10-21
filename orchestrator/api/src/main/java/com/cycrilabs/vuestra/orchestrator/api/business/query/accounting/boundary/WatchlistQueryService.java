package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistDTO;

public interface WatchlistQueryService {
    WatchlistDTO read();
}
