package com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskSuggestionDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FavouriteColleagueDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OfficePresenceDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ColleaguesQueryService {
    List<FavouriteColleagueDTO> readFavourites();

    OfficePresenceDTO readOfficePresence(@NotNull UUID organizationId, @NotNull LocalDate date)
            throws DataNotFoundException;

    List<DeskSuggestionDTO> suggestDesks(@NotNull UUID organizationId, @NotNull LocalDate date,
            @NotNull DeskBookingSlot slot) throws DataNotFoundException;
}
