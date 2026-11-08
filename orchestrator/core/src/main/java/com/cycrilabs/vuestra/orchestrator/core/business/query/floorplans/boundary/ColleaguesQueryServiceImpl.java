package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.ColleaguesQueryService;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.ColleaguesService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskSuggestionDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FavouriteColleagueDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OfficePresenceDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class ColleaguesQueryServiceImpl implements ColleaguesQueryService {
    private final ColleaguesService colleaguesService;

    @Override
    public List<FavouriteColleagueDTO> readFavourites() {
        return colleaguesService.readFavourites();
    }

    @Override
    public OfficePresenceDTO readOfficePresence(final UUID organizationId, final LocalDate date)
            throws DataNotFoundException {
        return colleaguesService.readOfficePresence(organizationId, date);
    }

    @Override
    public List<DeskSuggestionDTO> suggestDesks(final UUID organizationId, final LocalDate date,
            final DeskBookingSlot slot) throws DataNotFoundException {
        return colleaguesService.suggestDesks(organizationId, date, slot);
    }
}
