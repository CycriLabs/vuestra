package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import java.util.List;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.FavouriteColleagueDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ColleaguesQueryResource {
    /**
     * Read the favourite colleagues of the current person, ordered by name, with the
     * organizations both belong to and the next booking of each colleague in those of them that
     * show booker names.
     *
     * @return The favourite colleagues
     */
    @GET
    List<FavouriteColleagueDTO> read();
}
