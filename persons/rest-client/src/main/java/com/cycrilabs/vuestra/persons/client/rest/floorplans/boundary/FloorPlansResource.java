package com.cycrilabs.vuestra.persons.client.rest.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.SaveFloorPlanLayoutDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.client.rest.floorplans.entity.DeskBookingsRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface FloorPlansResource {
    @POST
    FloorPlanDTO createFloorPlan(@NotNull @Valid final CreateFloorPlanDTO floorPlan);

    @GET
    ListDTO<FloorPlanDTO> readFloorPlans(
            @QueryParam("organizationId") @NotNull final UUID organizationId);

    @GET
    @Path("{id}")
    FloorPlanDTO readFloorPlan(@PathParam("id") @NotNull final UUID id);

    @PUT
    @Path("{id}")
    FloorPlanDTO updateFloorPlan(@PathParam("id") @NotNull final UUID id,
            @NotNull @Valid final UpdateFloorPlanDTO floorPlan);

    @PUT
    @Path("{id}/layout")
    FloorPlanDTO saveLayout(@PathParam("id") @NotNull final UUID id,
            @NotNull @Valid final SaveFloorPlanLayoutDTO layout);

    @DELETE
    @Path("{id}")
    void deleteFloorPlan(@PathParam("id") @NotNull final UUID id);

    // Desks
    @GET
    @Path("{floorPlanId}/desks")
    List<DeskDTO> readDesks(@PathParam("floorPlanId") @NotNull final UUID floorPlanId);

    // Floor Plan Closures
    @GET
    @Path("{floorPlanId}/closures")
    List<FloorPlanClosureDTO> readClosures(
            @PathParam("floorPlanId") @NotNull final UUID floorPlanId);

    @POST
    @Path("{floorPlanId}/closures")
    FloorPlanClosureDTO createClosure(@PathParam("floorPlanId") @NotNull final UUID floorPlanId,
            @NotNull @Valid final CreateFloorPlanClosureDTO closure);

    @DELETE
    @Path("{floorPlanId}/closures/{closureId}")
    void deleteClosure(@PathParam("floorPlanId") @NotNull final UUID floorPlanId,
            @PathParam("closureId") @NotNull final UUID closureId);

    // Desk Booking Settings
    @GET
    @Path("settings")
    DeskBookingSettingsDTO readDeskBookingSettings(
            @QueryParam("organizationId") @NotNull final UUID organizationId);

    @PUT
    @Path("settings")
    DeskBookingSettingsDTO updateDeskBookingSettings(
            @QueryParam("organizationId") @NotNull final UUID organizationId,
            @NotNull @Valid final UpdateDeskBookingSettingsDTO settings);

    // Desk Availability
    @GET
    @Path("{floorPlanId}/availability")
    FloorPlanAvailabilityDTO readAvailability(
            @PathParam("floorPlanId") @NotNull final UUID floorPlanId,
            @QueryParam("date") @NotNull final LocalDate date,
            @QueryParam("personId") final UUID personId,
            @QueryParam("type") final DeskType type);

    // Desk Booking Management
    @POST
    @Path("bookings")
    DeskBookingDTO createBooking(
            @QueryParam("organizationId") @NotNull final UUID organizationId,
            @NotNull @Valid final CreateDeskBookingDTO booking);

    @GET
    @Path("bookings/{id}")
    DeskBookingDTO readBooking(@PathParam("id") @NotNull final UUID id);

    @GET
    @Path("bookings")
    ListDTO<DeskBookingDTO> readOrganizationBookings(
            @QueryParam("organizationId") @NotNull final UUID organizationId,
            @BeanParam @Valid final DeskBookingsRequestParamDTO requestParams);

    @GET
    @Path("bookings/mine")
    ListDTO<DeskBookingDTO> readMyBookings(
            @BeanParam @Valid final DeskBookingsRequestParamDTO requestParams);

    @DELETE
    @Path("bookings/{id}")
    void deleteBooking(@PathParam("id") @NotNull final UUID id);
}
