package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.client.rest.earnings.entity.EarningsCalendarParamDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.EarningsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.EarningsQueryResource;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class EarningsQueryResourceImpl implements EarningsQueryResource {
    private final EarningsQueryService service;

    @Override
    public EarningsCalendarDTO calendar(final EarningsCalendarParamDTO params) {
        try {
            return service.calendar(params.toFilter());
        } catch (final IllegalArgumentException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public EarningsSyncDTO readSync() {
        try {
            return service.readSync();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
