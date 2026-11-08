package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskSuggestionDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DeskSuggestionsQueryResource {
    /**
     * Suggest free desks for the current person on the same floor as favourite colleagues who
     * are in the office in an overlapping slot, closest first and at most five. Empty if the
     * organization hides booker names. Dates are checked like the free desk search.
     *
     * @param organizationId The organization ID
     * @param date The date
     * @param slot The slot
     * @return The suggested desks
     */
    @GET
    List<DeskSuggestionDTO> read(@PathParam("id") final UUID organizationId,
            @QueryParam("date") @NotNull final LocalDate date,
            @QueryParam("slot") @NotNull final DeskBookingSlot slot);
}
