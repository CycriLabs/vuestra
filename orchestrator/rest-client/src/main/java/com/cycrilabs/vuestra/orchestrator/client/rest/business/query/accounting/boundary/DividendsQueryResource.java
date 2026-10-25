package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendSyncDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DividendsQueryResource {
    /**
     * Reads the running or else the last finished dividend synchronization, scheduled or manual,
     * since the start of the application; 404 if none was started yet. {@code lastSuccessAt} is
     * the latest successful synchronization of any security, also from before the start.
     */
    @GET
    @Path("sync")
    DividendSyncDTO readSync();
}
