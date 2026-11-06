package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.client.rest.floorplans.entity.DeskBookingsRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

/**
 * Desk bookings of all employees of an organization, for its admins and owners; other members
 * are answered with HTTP 403, other organizations with HTTP 404.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface OrganizationDeskBookingsQueryResource {
    /**
     * Get the bookings of desks of the organization. Upcoming bookings and bookings without
     * status are ordered by date and slot, completed ones newest first.
     *
     * @param organizationId The organization ID
     * @param requestParams Date range or status, filters, search in desk, floor plan and
     *         person name, and paging
     * @return Page of bookings with the total count
     */
    @GET
    ListDTO<DeskBookingDTO> read(@PathParam("id") final UUID organizationId,
            @BeanParam @Valid final DeskBookingsRequestParamDTO requestParams);

    /**
     * Export the bookings of desks of the organization as CSV, with the filters of
     * {@link #read} but without paging. Columns: date, slot, floor plan, building, floor, desk,
     * person and the person who made the booking.
     *
     * @param organizationId The organization ID
     * @param requestParams Date range or status, filters and search; paging is ignored
     * @return UTF-8 CSV with byte order mark, as attachment
     */
    @GET
    @Path("export")
    @Produces("text/csv")
    Response export(@PathParam("id") final UUID organizationId,
            @BeanParam @Valid final DeskBookingsRequestParamDTO requestParams);
}
