package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.boundary.EarningsService;
import com.cycrilabs.vuestra.accounting.api.earnings.boundary.EarningsSyncService;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarFilterDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.EarningsQueryService;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class EarningsQueryServiceImpl implements EarningsQueryService {
    private final EarningsService service;
    private final EarningsSyncService syncService;

    @Override
    public EarningsCalendarDTO calendar(final EarningsCalendarFilterDTO filter) {
        return service.calendar(filter);
    }

    @Override
    public EarningsSyncDTO readSync() throws DataNotFoundException {
        return syncService.read();
    }
}
