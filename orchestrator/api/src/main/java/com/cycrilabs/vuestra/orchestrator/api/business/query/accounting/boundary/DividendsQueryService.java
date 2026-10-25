package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface DividendsQueryService {
    DividendSyncDTO readSync() throws DataNotFoundException;
}
