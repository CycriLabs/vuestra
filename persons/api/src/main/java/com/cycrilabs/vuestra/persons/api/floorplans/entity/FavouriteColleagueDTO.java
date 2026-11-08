package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.List;
import java.util.UUID;

/**
 * A favourite colleague of the current person.
 *
 * @param organizations
 *         the organizations both belong to, by name
 * @param nextBooking
 *         the next booking of the colleague from today on in these organizations, or
 *         {@code null}; organizations that hide booker names are left out
 */
public record FavouriteColleagueDTO(UUID personId, String firstName, String lastName,
                                    List<ColleagueOrganizationDTO> organizations,
                                    DeskBookingDTO nextBooking) {
}
