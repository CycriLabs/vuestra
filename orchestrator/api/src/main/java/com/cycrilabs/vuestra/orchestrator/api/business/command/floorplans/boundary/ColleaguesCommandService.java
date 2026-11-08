package com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FavouriteColleagueDTO;

public interface ColleaguesCommandService {
    /**
     * Marks a colleague as favourite of the current person.
     */
    ProcessResponseDTO<FavouriteColleagueDTO> add(@NotNull UUID colleagueId);

    /**
     * Removes a colleague from the favourites of the current person.
     */
    void remove(@NotNull UUID colleagueId);
}
