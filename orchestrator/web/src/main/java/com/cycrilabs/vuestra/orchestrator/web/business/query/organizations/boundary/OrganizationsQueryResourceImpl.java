package com.cycrilabs.vuestra.orchestrator.web.business.query.organizations.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.organizations.boundary.OrganizationsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskAnalyticsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskBookingSettingsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskPropertiesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskSuggestionsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.FloorPlansQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.FreeDesksQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.OfficePresenceQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.OrganizationDeskBookingSeriesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.OrganizationDeskBookingsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.organizations.boundary.OrganizationEmployeesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.organizations.boundary.OrganizationTeamsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.organizations.boundary.OrganizationsQueryResource;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonStatus;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class OrganizationsQueryResourceImpl implements OrganizationsQueryResource {
    private final OrganizationEmployeesQueryResource employeesResource;
    private final OrganizationTeamsQueryResource teamsResource;
    private final DeskPropertiesQueryResource deskPropertiesResource;
    private final FreeDesksQueryResource freeDesksResource;
    private final OfficePresenceQueryResource officePresenceResource;
    private final DeskSuggestionsQueryResource deskSuggestionsResource;
    private final DeskAnalyticsQueryResource deskAnalyticsResource;
    private final FloorPlansQueryResource floorPlansResource;
    private final DeskBookingSettingsQueryResource deskBookingSettingsResource;
    private final OrganizationDeskBookingsQueryResource deskBookingsResource;
    private final OrganizationDeskBookingSeriesQueryResource deskBookingSeriesResource;
    private final OrganizationsQueryService service;

    @Override
    public ListDTO<OrganizationDTO> read(final PersonStatus status) {
        return service.read(status);
    }

    @Override
    public OrganizationDTO read(final UUID id) {
        try {
            return service.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public OrganizationEmployeesQueryResource employees() {
        return employeesResource;
    }

    @Override
    public OrganizationTeamsQueryResource teams() {
        return teamsResource;
    }

    @Override
    public DeskPropertiesQueryResource deskProperties() {
        return deskPropertiesResource;
    }

    @Override
    public FreeDesksQueryResource freeDesks() {
        return freeDesksResource;
    }

    @Override
    public OfficePresenceQueryResource officePresence() {
        return officePresenceResource;
    }

    @Override
    public DeskSuggestionsQueryResource deskSuggestions() {
        return deskSuggestionsResource;
    }

    @Override
    public DeskAnalyticsQueryResource deskAnalytics() {
        return deskAnalyticsResource;
    }

    @Override
    public FloorPlansQueryResource floorPlans() {
        return floorPlansResource;
    }

    @Override
    public DeskBookingSettingsQueryResource deskBookingSettings() {
        return deskBookingSettingsResource;
    }

    @Override
    public OrganizationDeskBookingsQueryResource deskBookings() {
        return deskBookingsResource;
    }

    @Override
    public OrganizationDeskBookingSeriesQueryResource deskBookingSeries() {
        return deskBookingSeriesResource;
    }
}
