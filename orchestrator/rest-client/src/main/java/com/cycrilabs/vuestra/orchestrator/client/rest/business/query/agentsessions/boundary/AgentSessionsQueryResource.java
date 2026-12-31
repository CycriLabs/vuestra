package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.entity.AgentSessionsRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AgentSessionsQueryResource {
    /**
     * List the sessions the current user may read; see {@link AgentSessionsRequestParamDTO} for the
     * filters and sort fields. An invalid link or sort field is answered with 400. The project and
     * the Vuestra issues of a session are left out unless the user may read them or manage the
     * session.
     */
    @GET
    ListDTO<AgentSessionDTO> read(
            @BeanParam @Valid final AgentSessionsRequestParamDTO requestParams);

    /**
     * Read a session, with the same references left out as in the list.
     */
    @GET
    @Path("{id}")
    AgentSessionDTO read(@PathParam("id") final UUID id);

    /**
     * Owner, visibility and entries of a session; 403 without the permission {@code MANAGE}.
     */
    @GET
    @Path("{id}/access")
    AccessDTO readAccess(@PathParam("id") final UUID id);
}
