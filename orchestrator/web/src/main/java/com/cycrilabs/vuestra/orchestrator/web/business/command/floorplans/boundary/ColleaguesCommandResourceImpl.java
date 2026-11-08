package com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.ColleaguesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.ColleaguesCommandResource;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FavouriteColleagueDTO;

@RequiredArgsConstructor
@RequestScoped
public class ColleaguesCommandResourceImpl implements ColleaguesCommandResource {
    private final ColleaguesCommandService service;

    @Override
    public ProcessResponseDTO<FavouriteColleagueDTO> add(final UUID colleagueId) {
        return service.add(colleagueId);
    }

    @Override
    public void remove(final UUID colleagueId) {
        service.remove(colleagueId);
    }
}
