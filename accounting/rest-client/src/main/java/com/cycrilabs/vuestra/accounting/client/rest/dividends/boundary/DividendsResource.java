package com.cycrilabs.vuestra.accounting.client.rest.dividends.boundary;

import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.SyncDividendsDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DividendsResource {
    /**
     * Starts the synchronization of the dividends of the held securities with the configured
     * dividend data provider in the background and answers 202 with the started run in the
     * status {@code RUNNING}; its progress and result are read with {@code GET sync}. With
     * {@code force: true}, securities synchronized within the refresh interval are synchronized
     * as well. Answered with 409 while another run is in progress and with 503 if dividend data
     * is disabled or the provider is not configured. With {@code validateOnly=true}, only the
     * request is validated and answered with 204.
     */
    @POST
    @Path("sync")
    Response synchronize(final SyncDividendsDTO payload,
            @BeanParam final ExecutionParamDTO executionParams);

    /**
     * Reads the running or else the last finished dividend synchronization, scheduled or manual,
     * since the start of the application; 404 if none was started yet.
     */
    @GET
    @Path("sync")
    DividendSyncDTO readSync();
}
