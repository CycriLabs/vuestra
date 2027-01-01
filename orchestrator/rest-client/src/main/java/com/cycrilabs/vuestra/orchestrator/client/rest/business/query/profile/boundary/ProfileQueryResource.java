package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.profile.boundary;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.orchestrator.api.business.query.profile.entity.ProfilePermissionsDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ProfileQueryResource {
    @GET
    @Path("me")
    PersonDTO read();

    /**
     * The permissions the current user holds through their roles, sorted. For a token that is
     * limited to one purpose, only those it can use, and {@code limitedTo} names the purpose.
     */
    @GET
    @Path("me/permissions")
    ProfilePermissionsDTO readPermissions();
}
