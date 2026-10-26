package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarFilterDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface EarningsQueryService {
    EarningsCalendarDTO calendar(@Valid final EarningsCalendarFilterDTO filter);

    EarningsSyncDTO readSync() throws DataNotFoundException;
}
