package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.CalendarFeedQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.CalendarFeedQueryResource;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CalendarFeedDTO;

@RequiredArgsConstructor
@RequestScoped
public class CalendarFeedQueryResourceImpl implements CalendarFeedQueryResource {
    private final CalendarFeedQueryService service;

    @Override
    public CalendarFeedDTO readMine() {
        return service.readMine();
    }
}
