package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary;

import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.client.rest.earnings.entity.EarningsCalendarParamDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface EarningsQueryResource {
    /**
     * Earnings calendar: the stored earnings announcements of the watched and held securities
     * from {@code from} to {@code to} (default: three months before to three months after
     * today) for the {@code scope} ({@code ALL} (default), {@code WATCHED} or {@code OWNED}),
     * ordered by announcement date, with the securities without any stored announcement and
     * the last successful synchronization; the provider is never called. Answered with 400 if
     * {@code to} is before {@code from}.
     */
    @GET
    EarningsCalendarDTO calendar(@BeanParam final EarningsCalendarParamDTO params);

    /**
     * Reads the running or else the last finished earnings synchronization, scheduled or manual,
     * since the start of the application; 404 if none was started yet. {@code lastSuccessAt} is
     * the latest successful synchronization of any security, also from before the start.
     */
    @GET
    @Path("sync")
    EarningsSyncDTO readSync();
}
