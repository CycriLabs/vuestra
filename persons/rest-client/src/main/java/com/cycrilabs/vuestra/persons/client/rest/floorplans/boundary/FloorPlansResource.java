package com.cycrilabs.vuestra.persons.client.rest.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateFloorPlanDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface FloorPlansResource {
    @POST
    FloorPlanDTO createFloorPlan(@NotNull @Valid final CreateFloorPlanDTO floorPlan);

    @GET
    ListDTO<FloorPlanDTO> readFloorPlans(@QueryParam("organizationId") final UUID organizationId);

    @GET
    @Path("{id}")
    FloorPlanDTO readFloorPlan(@PathParam("id") @NotNull final UUID id);

    @PATCH
    @Path("{id}")
    FloorPlanDTO updateFloorPlan(@PathParam("id") @NotNull final UUID id,
            @NotNull @Valid final UpdateFloorPlanDTO floorPlan);

    @DELETE
    @Path("{id}")
    void deleteFloorPlan(@PathParam("id") @NotNull final UUID id);

    // Desk Management
    @POST
    @Path("{floorPlanId}/desks")
    DeskDTO createDesk(@PathParam("floorPlanId") @NotNull final UUID floorPlanId,
            @NotNull @Valid final CreateDeskDTO desk);

    @GET
    @Path("{floorPlanId}/desks")
    List<DeskDTO> readDesks(@PathParam("floorPlanId") @NotNull final UUID floorPlanId);

    @PATCH
    @Path("{floorPlanId}/desks/{deskId}")
    DeskDTO updateDesk(@PathParam("floorPlanId") @NotNull final UUID floorPlanId,
            @PathParam("deskId") @NotNull final UUID deskId,
            @NotNull @Valid final UpdateDeskDTO desk);

    @DELETE
    @Path("{floorPlanId}/desks/{deskId}")
    void deleteDesk(@PathParam("floorPlanId") @NotNull final UUID floorPlanId,
            @PathParam("deskId") @NotNull final UUID deskId);

    // Desk Availability
    @GET
    @Path("{floorPlanId}/desks/availability")
    List<DeskAvailabilityDTO> checkDeskAvailability(
            @PathParam("floorPlanId") @NotNull final UUID floorPlanId,
            @QueryParam("date") @NotNull final LocalDate date);

    // Desk Booking Management
    @POST
    @Path("bookings")
    DeskBookingDTO createBooking(@NotNull @Valid final CreateDeskBookingDTO booking);

    @GET
    @Path("bookings")
    ListDTO<DeskBookingDTO> readBookings(@QueryParam("userId") final UUID userId,
            @QueryParam("deskId") final UUID deskId,
            @QueryParam("startDate") final LocalDate startDate,
            @QueryParam("endDate") final LocalDate endDate);

    @DELETE
    @Path("bookings/{id}")
    void deleteBooking(@PathParam("id") @NotNull final UUID id);
}
