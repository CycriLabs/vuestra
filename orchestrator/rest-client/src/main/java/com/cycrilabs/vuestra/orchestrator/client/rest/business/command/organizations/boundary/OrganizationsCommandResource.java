package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.organizations.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.DeskBookingSettingsCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.DeskPropertiesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.FloorPlansCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.OrganizationDeskBookingSeriesCommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary.OrganizationDeskBookingsCommandResource;
import com.cycrilabs.vuestra.persons.api.organizations.entity.CreateOrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.UpdateOrganizationDTO;

/**
 * Commands on the organizations of the current person. Organizations the person is not employed
 * by are rejected with HTTP 404, missing roles with HTTP 403 and violated rules, e.g. changes of
 * an archived organization, with HTTP 400 {@code VALIDATION_ERROR}.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface OrganizationsCommandResource {
    /**
     * Create an organization owned by the current person; requires a person connected to the
     * login (HTTP 403 otherwise).
     *
     * @param request The organization to create
     * @return The created organization
     */
    @POST
    ProcessResponseDTO<OrganizationDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateOrganizationDTO> request);

    /**
     * Replace name, email and address of an organization; requires the role admin or owner.
     *
     * @param id The organization ID
     * @param request The organization data
     * @return The updated organization
     */
    @PUT
    @Path("{id}")
    ProcessResponseDTO<OrganizationDTO> update(@PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateOrganizationDTO> request);

    /**
     * Archive an organization, making it read-only; requires the role owner.
     *
     * @param id The organization ID
     * @return The archived organization
     */
    @POST
    @Path("{id}/archive")
    ProcessResponseDTO<OrganizationDTO> archive(@PathParam("id") final UUID id);

    /**
     * Restore an archived organization; requires the role owner.
     *
     * @param id The organization ID
     * @return The restored organization
     */
    @POST
    @Path("{id}/restore")
    ProcessResponseDTO<OrganizationDTO> restore(@PathParam("id") final UUID id);

    @Path("{id}/employees")
    OrganizationEmployeesCommandResource employees();

    @Path("{id}/teams")
    OrganizationTeamsCommandResource teams();

    @Path("{id}/properties/desk")
    DeskPropertiesCommandResource deskProperties();

    @Path("{id}/floor-plans")
    FloorPlansCommandResource floorPlans();

    @Path("{id}/desk-bookings")
    OrganizationDeskBookingsCommandResource deskBookings();

    @Path("{id}/desk-booking-series")
    OrganizationDeskBookingSeriesCommandResource deskBookingSeries();

    @Path("{id}/desk-booking-settings")
    DeskBookingSettingsCommandResource deskBookingSettings();
}
