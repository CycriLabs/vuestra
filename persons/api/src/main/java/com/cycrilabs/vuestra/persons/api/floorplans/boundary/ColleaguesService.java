package com.cycrilabs.vuestra.persons.api.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskSuggestionDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FavouriteColleagueDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OfficePresenceDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Favourite colleagues of the current person, who is in the office, and desks close to the
 * favourites. Organizations that hide booker names from employees take part only with counts.
 */
public interface ColleaguesService {
    /**
     * The favourite colleagues of the current person, ordered by name.
     */
    List<FavouriteColleagueDTO> readFavourites();

    /**
     * Marks a colleague as favourite; adding a favourite again keeps it.
     *
     * @throws DataNotFoundException
     *         if the colleague is not employed in an organization of the current person
     * @throws com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException
     *         with {@code COLLEAGUE_SELF} for the current person
     */
    FavouriteColleagueDTO addFavourite(UUID colleagueId) throws DataNotFoundException;

    /**
     * Removes a colleague from the favourites, if present.
     */
    void removeFavourite(UUID colleagueId);

    /**
     * The floor plans of the organization the current person sees, with the booked desks per half
     * day and the bookings of the day; for members.
     */
    OfficePresenceDTO readOfficePresence(UUID organizationId, LocalDate date)
            throws DataNotFoundException;

    /**
     * Free desks for the current person on the same floor as favourite colleagues who are in the
     * office in an overlapping slot, closest first; empty if the organization hides booker names.
     */
    List<DeskSuggestionDTO> suggestDesks(UUID organizationId, LocalDate date,
            DeskBookingSlot slot) throws DataNotFoundException;
}
