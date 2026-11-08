package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.ColleaguesCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.AddFavouriteColleagueProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control.RemoveFavouriteColleagueProcess;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FavouriteColleagueDTO;

@RequiredArgsConstructor
@RequestScoped
public class ColleaguesCommandServiceImpl implements ColleaguesCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<FavouriteColleagueDTO> add(final UUID colleagueId) {
        return processStarter.startProcess(AddFavouriteColleagueProcess.class,
                Map.of(ProcessConstants.ENTITY_ID, colleagueId));
    }

    @Override
    public void remove(final UUID colleagueId) {
        processStarter.startProcess(RemoveFavouriteColleagueProcess.class,
                Map.of(ProcessConstants.ENTITY_ID, colleagueId));
    }
}
