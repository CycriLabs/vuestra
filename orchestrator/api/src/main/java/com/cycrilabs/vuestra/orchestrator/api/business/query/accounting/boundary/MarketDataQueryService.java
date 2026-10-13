package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface MarketDataQueryService {
    ListDTO<InstrumentDTO> searchInstruments(final String search);

    InstrumentDTO readInstrument(final String symbol) throws DataNotFoundException;
}
