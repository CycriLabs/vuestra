package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

/**
 * Floor plans of an organization of the current person; other organizations and their floor
 * plans are reported as HTTP 404.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface FloorPlansQueryResource {
    /**
     * Get the floor plans of the organization, with their floors and number of desks but without
     * layout and desks.
     *
     * @param organizationId The organization ID
     * @return List of floor plans
     */
    @GET
    ListDTO<FloorPlanDTO> read(@PathParam("id") final UUID organizationId);

    /**
     * Get a floor plan with layout and desks.
     *
     * @param organizationId The organization ID
     * @param floorPlanId The floor plan ID
     * @return The floor plan
     */
    @GET
    @Path("{floorPlanId}")
    FloorPlanDTO read(@PathParam("id") final UUID organizationId,
            @PathParam("floorPlanId") final UUID floorPlanId);

    /**
     * Get the desks of a type of a floor plan with their bookings on a date, the booking persons
     * and whether a booking is mine, plus the booking window. Desks restricted to teams the person
     * is no member of are marked as restricted.
     *
     * @param organizationId The organization ID
     * @param floorPlanId The floor plan ID
     * @param date The date
     * @param personId The person the restrictions apply to, e.g. an employee an admin books
     *         for; the current person if missing. Other persons require the role admin or owner
     *         (HTTP 403 otherwise).
     * @param type The type of the desks, e.g. parking spaces; desks if missing. The capacity
     *         cap and the upcoming-booking limit are those of this type.
     * @return The availability
     */
    @GET
    @Path("{floorPlanId}/availability")
    FloorPlanAvailabilityDTO readAvailability(@PathParam("id") final UUID organizationId,
            @PathParam("floorPlanId") final UUID floorPlanId,
            @QueryParam("date") @NotNull final LocalDate date,
            @QueryParam("personId") final UUID personId,
            @QueryParam("type") @DefaultValue("DESK") final DeskType type);

    /**
     * Get the closures of a floor plan, ordered by their start.
     *
     * @param organizationId The organization ID
     * @param floorPlanId The floor plan ID
     * @return The closures
     */
    @GET
    @Path("{floorPlanId}/closures")
    List<FloorPlanClosureDTO> readClosures(@PathParam("id") final UUID organizationId,
            @PathParam("floorPlanId") final UUID floorPlanId);

    /**
     * Get a background image of a floor plan; images of other floor plans are reported as HTTP
     * 404.
     *
     * @param organizationId The organization ID
     * @param floorPlanId The floor plan ID
     * @param imageId The image ID
     * @return The image
     */
    @GET
    @Path("{floorPlanId}/images/{imageId}")
    @Produces(MediaType.WILDCARD)
    Response readImage(@PathParam("id") final UUID organizationId,
            @PathParam("floorPlanId") final UUID floorPlanId,
            @PathParam("imageId") final UUID imageId);
}
