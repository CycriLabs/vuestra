package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;

/**
 * Public icons of securities, e.g. company logos, so clients can load them with a plain
 * {@code <img src>} without a token. A root resource of its own, because the resource locators
 * of {@code business/query} require an authenticated user.
 */
@Path("public/accounting/securities")
public interface SecurityIconsResource {
    /**
     * Reads the icon of the security as image; 404 if the security does not exist or has no icon.
     * The response may be cached by the browser.
     */
    @GET
    @Path("{id}/icon")
    @Produces("image/*")
    Response read(@PathParam("id") final UUID id);
}
