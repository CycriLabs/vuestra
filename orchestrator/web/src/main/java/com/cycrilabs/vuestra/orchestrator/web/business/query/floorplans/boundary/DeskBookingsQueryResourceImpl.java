package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import java.time.LocalDate;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.DeskBookingsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskBookingsQueryResource;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class DeskBookingsQueryResourceImpl implements DeskBookingsQueryResource {
    private final DeskBookingsQueryService service;

    @Override
    public ListDTO<DeskBookingDTO> readMine(final LocalDate from) {
        return service.readMine(from);
    }
}
