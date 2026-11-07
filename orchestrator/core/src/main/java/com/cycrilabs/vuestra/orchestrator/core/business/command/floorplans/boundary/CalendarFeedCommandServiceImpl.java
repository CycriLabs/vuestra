package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.CalendarFeedCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.RegenerateCalendarFeedProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.RevokeCalendarFeedProcess;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CalendarFeedDTO;

@RequiredArgsConstructor
@RequestScoped
public class CalendarFeedCommandServiceImpl implements CalendarFeedCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<CalendarFeedDTO> regenerate() {
        return processStarter.startProcess(RegenerateCalendarFeedProcess.class);
    }

    @Override
    public void revoke() {
        processStarter.startProcess(RevokeCalendarFeedProcess.class);
    }
}
