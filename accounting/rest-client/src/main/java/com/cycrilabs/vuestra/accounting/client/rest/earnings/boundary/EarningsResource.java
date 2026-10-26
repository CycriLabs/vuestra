package com.cycrilabs.vuestra.accounting.client.rest.earnings.boundary;

import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;
import com.cycrilabs.vuestra.accounting.client.rest.earnings.entity.EarningsCalendarParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface EarningsResource {
    /**
     * Reads the earnings calendar: the stored earnings announcements of the watched and held
     * securities from {@code from} to {@code to} (default: three months before to three months
     * after today) for the {@code scope} (default {@code ALL}), with the securities without
     * any stored announcement and the last successful synchronization; the provider is never
     * called. Answered with 400 if {@code to} is before {@code from}.
     */
    @GET
    EarningsCalendarDTO calendar(@BeanParam final EarningsCalendarParamDTO params);

    /**
     * Starts the synchronization of the earnings of the watched and held securities with the
     * configured earnings data provider in the background and answers 202 with the started run
     * in the status {@code RUNNING}; its progress and result are read with {@code GET sync}.
     * With {@code force: true}, securities synchronized within the refresh interval are
     * synchronized as well. Answered with 409 while another run is in progress and with 503 if
     * earnings data is disabled or the provider is not configured. With
     * {@code validateOnly=true}, only the request is validated and answered with 204.
     */
    @POST
    @Path("sync")
    Response synchronize(final SyncEarningsDTO payload,
            @BeanParam final ExecutionParamDTO executionParams);

    /**
     * Reads the running or else the last finished earnings synchronization, scheduled or manual,
     * since the start of the application; 404 if none was started yet.
     */
    @GET
    @Path("sync")
    EarningsSyncDTO readSync();
}
