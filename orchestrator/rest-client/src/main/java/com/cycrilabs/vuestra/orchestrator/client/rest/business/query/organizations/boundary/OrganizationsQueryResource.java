package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.organizations.boundary;

import java.util.UUID;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskAnalyticsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskBookingSettingsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskPropertiesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskSuggestionsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.FloorPlansQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.FreeDesksQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.OfficePresenceQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.OrganizationDeskBookingSeriesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.OrganizationDeskBookingsQueryResource;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonStatus;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface OrganizationsQueryResource {
    /**
     * Get the organizations the current person is employed by, with the person's role and the
     * number of active employees.
     *
     * @param status Only organizations with this status; all if not given
     * @return List of organizations
     */
    @GET
    ListDTO<OrganizationDTO> read(@QueryParam("status") final PersonStatus status);

    /**
     * Get an organization of the current person; other organizations are reported as HTTP 404.
     *
     * @param id The organization ID
     * @return The organization
     */
    @GET
    @Path("{id}")
    OrganizationDTO read(@PathParam("id") final UUID id);

    @Path("{id}/employees")
    OrganizationEmployeesQueryResource employees();

    @Path("{id}/teams")
    OrganizationTeamsQueryResource teams();

    @Path("{id}/properties/desk")
    DeskPropertiesQueryResource deskProperties();

    @Path("{id}/free-desks")
    FreeDesksQueryResource freeDesks();

    @Path("{id}/office-presence")
    OfficePresenceQueryResource officePresence();

    @Path("{id}/desk-suggestions")
    DeskSuggestionsQueryResource deskSuggestions();

    @Path("{id}/desk-analytics")
    DeskAnalyticsQueryResource deskAnalytics();

    @Path("{id}/floor-plans")
    FloorPlansQueryResource floorPlans();

    @Path("{id}/desk-booking-settings")
    DeskBookingSettingsQueryResource deskBookingSettings();

    @Path("{id}/desk-bookings")
    OrganizationDeskBookingsQueryResource deskBookings();

    @Path("{id}/desk-booking-series")
    OrganizationDeskBookingSeriesQueryResource deskBookingSeries();
}
