package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.DeskBookingsQueryService;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FloorPlansService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class DeskBookingsQueryServiceImpl implements DeskBookingsQueryService {
    private final FloorPlansService service;

    @Override
    public ListDTO<DeskBookingDTO> readMine(final DeskBookingsRequestDTO request) {
        return service.readMyBookings(request);
    }
}
