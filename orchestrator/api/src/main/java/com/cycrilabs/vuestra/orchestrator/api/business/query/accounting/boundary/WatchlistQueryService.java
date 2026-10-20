package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

public interface WatchlistQueryService {
    ListDTO<WatchlistEntryDTO> read();
}
