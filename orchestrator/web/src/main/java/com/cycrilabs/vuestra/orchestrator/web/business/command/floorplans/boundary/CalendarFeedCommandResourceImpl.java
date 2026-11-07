package com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.CalendarFeedCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.CalendarFeedCommandResource;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CalendarFeedDTO;

@RequiredArgsConstructor
@RequestScoped
public class CalendarFeedCommandResourceImpl implements CalendarFeedCommandResource {
    private final CalendarFeedCommandService service;

    @Override
    public ProcessResponseDTO<CalendarFeedDTO> regenerate() {
        return service.regenerate();
    }

    @Override
    public void revoke() {
        service.revoke();
    }
}
